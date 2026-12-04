package com.havamania

import java.io.IOException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.cancellation.CancellationException
import okhttp3.ResponseBody
import retrofit2.Response

internal suspend fun validateAssistantPhotoAccess(owner: String, currentOwner: () -> String?,
    pending: suspend () -> Boolean, blocked: () -> Exception) {
    suspend fun ensureOwner() {
        currentCoroutineContext().ensureActive()
        if (currentOwner() != owner) throw CancellationException("Photo account changed")
    }
    ensureOwner()
    val withdrawn = pending()
    ensureOwner()
    if (withdrawn) throw blocked()
}

/** Caller owns the accepted body; rejected/401 bodies are always closed. Never retries timeouts. */
internal suspend fun <T> assistantPhotoExchange(authorization: suspend (Boolean) -> String,
    checkAccess: suspend () -> Unit, send: suspend (String) -> Response<T>): Response<T> {
    fun close(response: Response<T>) {
        (response.body() as? ResponseBody)?.close()
        response.errorBody()?.close()
    }
    suspend fun validate(response: Response<T>) {
        try { checkAccess() } catch (error: Throwable) { close(response); throw error }
    }
    suspend fun attempt(refresh: Boolean): Response<T> {
        checkAccess()
        val header = authorization(refresh).takeIf { it.isNotBlank() } ?: throw IOException("Missing photo authorization")
        checkAccess()
        return send(header).also { validate(it) }
    }
    var response = attempt(false)
    if (response.code() == 401) {
        close(response)
        response = attempt(true)
    }
    return response
}
