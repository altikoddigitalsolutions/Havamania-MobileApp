package com.havamania

import android.util.Log
import kotlinx.coroutines.flow.first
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

    private suspend fun checkPhotoOwner(owner: String) = validateAssistantPhotoAccess(owner,
        currentOwner = { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid },
        pending = { AndroidAssistantWithdrawalStore().photoBlocked(owner) },
        blocked = { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "Asistan izinlerini kontrol et.") })

    private suspend fun <T> photoResponse(owner: String, action: suspend (String) -> retrofit2.Response<T>): retrofit2.Response<T> {
        checkPhotoOwner(owner)
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser ?: throw CancellationException("Account changed")
        return assistantPhotoExchange(authorization = { refresh ->
            val token = user.getIdToken(refresh).await()?.token?.takeIf { it.isNotBlank() } ?: throw IOException()
            "Bearer $token"
        }, checkAccess = { checkPhotoOwner(owner) }, send = action)
    }

    internal suspend fun readHistoryPhoto(id: String, variant: String, owner: String): ByteArray = withContext(Dispatchers.IO) {
        val canonical = canonicalPhotoId(id) ?: throw AssistantPhotoReadFailure(PhotoReadProblem.NOT_FOUND, "Fotoğraf kaydı geçerli değil.")
        require(variant in setOf("preview", "full"))
        historicalReads.acquire()
        try {
            val response = readAssistantPhotoWithRetry(checkAccess = { checkPhotoOwner(owner) }, request = {
                photoResponse(owner) { authorization ->
                    readCancellableAssistantPhoto(api.readPhoto(authorization, AssistantPhotoReadRequest(canonical, variant)),
                        variant) { checkPhotoOwner(owner) }
                }
            })
            val bytes = response.body() ?: throw IOException()
            checkPhotoOwner(owner)
            bytes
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
            if (user.uid != owner) throw CancellationException("Photo account changed")
            validateAssistantPhotoAccess(owner,
                currentOwner = { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid },
                pending = { AndroidAssistantWithdrawalStore().photoBlocked(owner) },
                blocked = { AssistantConsentRequiredException() })
        }
        val response = assistantPhotoExchange(authorization = { refresh ->
            val token = user.getIdToken(refresh).await()?.token?.takeIf { it.isNotBlank() } ?: throw IOException()
            "Bearer $token"
        }, checkAccess = { checkOwner() }, send = { authorization -> requestAssistantPhoto(api, authorization, bytes) })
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
            val request = BackendChatbotAskRequest(question = question, request_id = requestId,
                consent_version = consent.version, health_consent = consent.health_accepted && personalization,
                health_consent_version = consent.health?.version.takeIf { consent.health_accepted && personalization },
                conversation_id = sessionId, tone = tone, personalization_enabled = personalization,
                selected_interests = if (personalization) interests else null, context = context,
                attachment_ids = attachmentIds.takeIf { it.isNotEmpty() })
            val withdrawal = AndroidAssistantWithdrawalStore()
            val response = assistantAskExchange(currentUser.uid, request,
                currentOwner = { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid },
                token = { refresh ->
                    try { currentUser.getIdToken(refresh).await()?.token }
                    catch (cancel: CancellationException) { throw cancel }
                    catch (_: Exception) { null }
                }, pendingWithdrawal = { withdrawal.pending(currentUser.uid) },
                healthBlocked = { withdrawal.healthBlocked(currentUser.uid) },
                personalizationEnabled = {
                    com.havamania.ui.theme.ThemeManager.getAssistantPreferences(
                        com.google.firebase.FirebaseApp.getInstance().applicationContext, currentUser.uid)
                        .first().personalizationEnabled
                }, send = { authorization, body -> api.ask(authorization, body) })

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

        } catch (_: AssistantConsentRequiredException) {
            AssistantResult.ConsentRequired
        } catch (_: AssistantTokenUnavailable) {
            AssistantResult.ConfigurationError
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
