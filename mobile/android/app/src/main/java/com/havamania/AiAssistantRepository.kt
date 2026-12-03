package com.havamania

import android.util.Log
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException

class AiAssistantRepository(
    private val api: BackendChatbotService = BackendChatbotFactory.create()
) {
    private companion object { val historicalReads = kotlinx.coroutines.sync.Semaphore(4) }

    private suspend fun checkPhotoOwner(owner: String) {
        kotlinx.coroutines.currentCoroutineContext().ensureActive()
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid != owner) throw CancellationException("Account changed")
        if (AndroidAssistantWithdrawalStore().pending(owner)) throw AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "Asistan izinlerini kontrol et.")
    }

    private suspend fun <T> photoResponse(owner: String, action: suspend (String) -> retrofit2.Response<T>): retrofit2.Response<T> {
        checkPhotoOwner(owner)
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: throw CancellationException("Account changed")
        var token = user.getIdToken(false).await()?.token ?: throw IOException()
        checkPhotoOwner(owner)
        var response = action("Bearer $token")
        if (response.code() == 401) {
            response.errorBody()?.close()
            token = user.getIdToken(true).await()?.token ?: throw IOException()
            checkPhotoOwner(owner)
            response = action("Bearer $token")
        }
        try { checkPhotoOwner(owner) }
        catch (error: Exception) {
            (response.body() as? okhttp3.ResponseBody)?.close()
            response.errorBody()?.close()
            throw error
        }
        return response
    }

    internal suspend fun readHistoryPhoto(id: String, variant: String, owner: String): ByteArray = withContext(Dispatchers.IO) {
        val canonical = canonicalPhotoId(id) ?: throw AssistantPhotoReadFailure(PhotoReadProblem.NOT_FOUND, "Fotoğraf kaydı geçerli değil.")
        require(variant in setOf("preview", "full"))
        historicalReads.acquire()
        try {
            var retried = false
            while (true) {
                val response = photoResponse(owner) { api.readPhoto(it, AssistantPhotoReadRequest(canonical, variant)) }
                if (response.isSuccessful) {
                    val body = response.body() ?: throw IOException()
                    val context = kotlinx.coroutines.currentCoroutineContext()
                    val bytes = readHistoricalPhotoBody(body, variant) { context.ensureActive() }
                    checkPhotoOwner(owner)
                    return@withContext bytes
                }
                val failure = photoReadFailure(response)
                if (!retried && response.code() == 503 && failure.retryAfter in 1..30) {
                    retried = true
                    kotlinx.coroutines.delay(failure.retryAfter * 1000)
                    checkPhotoOwner(owner)
                } else throw failure
            }
            @Suppress("UNREACHABLE_CODE") byteArrayOf()
        } finally { historicalReads.release() }
    }

    internal suspend fun listHistoryPhotos(conversation: String, owner: String): List<AssistantHistoryPhoto> = withContext(Dispatchers.IO) {
        val id = canonicalPhotoId(conversation) ?: throw IOException()
        val response = photoResponse(owner) { api.listPhotos(it, AssistantPhotoListRequest(id)) }
        if (!response.isSuccessful) throw photoReadFailure(response)
        val body = response.body() ?: throw IOException()
        if (canonicalPhotoId(body.conversation_id) != id || body.photos.size > 10000) throw IOException()
        checkPhotoOwner(owner)
        body.photos
    }

    internal suspend fun deleteHistoryConversation(id: String, owner: String) = withContext(Dispatchers.IO) {
        suspend fun checkOwner() {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid != owner)
                throw CancellationException("Account changed")
        }
        deleteAssistantConversation(api, id, authorization = { refresh ->
            checkOwner()
            val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: throw CancellationException("Account changed")
            val token = user.getIdToken(refresh).await()?.token ?: throw IOException()
            "Bearer $token"
        }, checkOwner = { checkOwner() })
    }

    suspend fun uploadPhoto(bytes: ByteArray, owner: String): String = withContext(Dispatchers.IO) {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            ?: throw TerminalAssistantException("Fotoğraf göndermek için giriş yapın.")
        suspend fun checkOwner() {
            check(user.uid == owner && com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid == owner)
            if (AndroidAssistantWithdrawalStore().pending(owner)) throw AssistantConsentRequiredException()
        }
        checkOwner()
        var token = user.getIdToken(false).await()?.token ?: throw java.io.IOException()
        kotlinx.coroutines.currentCoroutineContext().ensureActive()
        checkOwner()
        var response = requestAssistantPhoto(api, "Bearer $token", bytes)
        if (response.code() == 401) {
            token = user.getIdToken(true).await()?.token ?: throw java.io.IOException()
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            checkOwner()
            response = requestAssistantPhoto(api, "Bearer $token", bytes)
        }
        kotlinx.coroutines.currentCoroutineContext().ensureActive()
        checkOwner()
        if (!response.isSuccessful) {
            if (BuildConfig.DEBUG) Log.w("ASSISTANT_DEBUG", "PHOTO_UPLOAD_FAILED | httpCode=${response.code()}")
            throw assistantPhotoHttpFailure(response.code(), response.errorBody()?.string(), response.headers()["Retry-After"])
        }
        assistantPhotoReceiptId(response.body())
    }

    suspend fun getBotConfig(): AltikodBotConfig? = withContext(Dispatchers.IO) {
        null
    }

    private fun isRejectionNotice(content: String): Boolean {
        val normalized = content.lowercase(java.util.Locale("tr")).trim().trimEnd('.', '!', ' ')
        return normalized == "lütfen geçerli bir soru sorunuz"
    }

    suspend fun getAssistantResponse(
        question: String,
        sessionId: String,
        requestId: String,
        consent: AssistantConsentDocument,
        tone: String,
        personalization: Boolean,
        interests: List<String>,
        context: AssistantClientContext,
        attachmentIds: List<String> = emptyList()
    ): AssistantResult = withContext(Dispatchers.IO) {

        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            return@withContext AssistantResult.ConfigurationError
        }

        if (assistantQuestionTooLong(question)) return@withContext AssistantResult.TooLong
        if (question.isBlank()) {
            return@withContext AssistantResult.QuestionRejected
        }

        if (BuildConfig.DEBUG) {
            Log.d("ASSISTANT_DEBUG", "ASSISTANT_REQUEST_START | requestId=$requestId")
        }

        try {
            var token = try {
                currentUser.getIdToken(false).await()?.token
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                null
            }

            if (token.isNullOrBlank()) {
                return@withContext AssistantResult.ConfigurationError
            }

            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            check(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid == currentUser.uid)
            var request = BackendChatbotAskRequest(question = question, request_id = requestId,
                consent_version = consent.version, health_consent = consent.health_accepted && personalization,
                health_consent_version = consent.health?.version.takeIf { consent.health_accepted && personalization },
                conversation_id = sessionId, tone = tone, personalization_enabled = personalization,
                selected_interests = if (personalization) interests else null, context = context,
                attachment_ids = attachmentIds.takeIf { it.isNotEmpty() })
            if (AndroidAssistantWithdrawalStore().pending(currentUser.uid)) return@withContext AssistantResult.ConsentRequired
            request = applyAssistantHealthPrivacy(request, AndroidAssistantWithdrawalStore().healthBlocked(currentUser.uid))
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            check(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid == currentUser.uid)
            var response = api.ask("Bearer $token", request)

            // Handle 401 token refresh (max 1 retry)
            if (response.code() == 401) {
                try {
                    token = currentUser.getIdToken(true).await()?.token
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) {
                    token = null
                }
                if (!token.isNullOrBlank()) {
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    check(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid == currentUser.uid)
                    if (AndroidAssistantWithdrawalStore().pending(currentUser.uid)) return@withContext AssistantResult.ConsentRequired
                    request = applyAssistantHealthPrivacy(request, AndroidAssistantWithdrawalStore().healthBlocked(currentUser.uid))
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    check(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid == currentUser.uid)
                    response = api.ask("Bearer $token", request)
                }
            }

            if (!response.isSuccessful) {
                val code = response.code()
if (BuildConfig.DEBUG) {
                    Log.e("ASSISTANT_DEBUG", "ASSISTANT_REQUEST_FAILED | requestId=$requestId | httpCode=$code")
}
                val error = response.errorBody()?.string()
                if (code == 409 && error?.contains("photos_disabled") == true) throw PhotosDisabledException()
                return@withContext assistantHttpFailure(code, error, response.headers()["Retry-After"])
            }

            val body = response.body()
            val content = body?.answer?.trim() ?: ""

            if (content.isBlank()) {
if (BuildConfig.DEBUG) {
                    Log.e("ASSISTANT_DEBUG", "ASSISTANT_REQUEST_FAILED | requestId=$requestId | stage=EMPTY_RESPONSE")
}
                return@withContext AssistantResult.EmptyResponse
            }

            if (isRejectionNotice(content)) {
if (BuildConfig.DEBUG) {
                    Log.e("ASSISTANT_DEBUG", "ASSISTANT_REQUEST_FAILED | requestId=$requestId | stage=QUESTION_REJECTED")
}
                return@withContext AssistantResult.QuestionRejected
            }

            if (body?.conversation_id != null && body.conversation_id != sessionId) {
                return@withContext AssistantResult.ParseError
            }
            AssistantResult.Success(content, body?.message_id, body?.disclaimer)

        } catch (e: CancellationException) {
            throw e
        } catch (e: PhotosDisabledException) {
            throw e
        } catch (e: SocketTimeoutException) {
if (BuildConfig.DEBUG) {
                Log.e("ASSISTANT_DEBUG", "ASSISTANT_REQUEST_FAILED | requestId=$requestId | stage=TIMEOUT")
}
            AssistantResult.Timeout
        } catch (e: IOException) {
if (BuildConfig.DEBUG) {
                Log.e("ASSISTANT_DEBUG", "ASSISTANT_REQUEST_FAILED | requestId=$requestId | stage=NETWORK")
}
            AssistantResult.NetworkError
        } catch (e: Exception) {
if (BuildConfig.DEBUG) {
                Log.e("ASSISTANT_DEBUG", "ASSISTANT_REQUEST_FAILED | requestId=$requestId | stage=UNKNOWN")
}
            AssistantResult.UnknownError(e.javaClass.simpleName)
        }
    }
}
