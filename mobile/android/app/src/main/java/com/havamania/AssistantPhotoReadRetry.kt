package com.havamania

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import retrofit2.Response

/** Only a single short 503 retry is allowed; every attempt revalidates access. */
internal suspend fun <T> readAssistantPhotoWithRetry(
    checkAccess: suspend () -> Unit,
    request: suspend () -> Response<T>,
    wait: suspend (Long) -> Unit = { delay(it) }
): Response<T> {
    var retried = false
    while (true) {
        currentCoroutineContext().ensureActive()
        checkAccess()
        val response = request()
        if (response.isSuccessful) return response
        val failure = photoReadFailure(response)
        val retrySeconds = response.headers()["Retry-After"]?.toLongOrNull()?.takeIf { it in 1..30 }
        if (retried || response.code() != 503 || retrySeconds == null) throw failure
        retried = true
        currentCoroutineContext().ensureActive()
        checkAccess()
        wait(retrySeconds * 1000)
    }
}
