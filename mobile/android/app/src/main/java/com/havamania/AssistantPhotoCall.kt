package com.havamania

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.awaitResponse

/** Keep cancellation attached to the HTTP call until streaming, not just headers, finishes. */
internal suspend fun readCancellableAssistantPhoto(
    call: Call<ResponseBody>, variant: String, checkAccess: suspend () -> Unit
): Response<ByteArray> = withContext(Dispatchers.IO) {
    coroutineScope {
        val cancellation = launch(start = CoroutineStart.UNDISPATCHED) {
            try { awaitCancellation() } finally { call.cancel() }
        }
        try {
            checkAccess()
            val response = call.awaitResponse()
            if (!response.isSuccessful) {
                Response.error(response.errorBody() ?: throw java.io.IOException("Missing photo error body"), response.raw())
            } else {
                val body = response.body() ?: throw java.io.IOException("Missing photo body")
                val bytes = readHistoricalPhotoBody(body, variant, checkAccess)
                Response.success(bytes, response.raw())
            }
        } catch (error: Exception) {
            currentCoroutineContext().ensureActive()
            throw error
        } finally {
            cancellation.cancelAndJoin()
        }
    }
}
