package com.havamania

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.*
import okhttp3.*

internal object PlaceNameNetwork {
    val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()
}

internal const val MAX_PLACE_NAME_BYTES = 64L * 1024

/** Cancellation closes the socket even while headers or a partial body are being read. */
internal suspend fun readNetworkPlaceName(call: Call): String? = suspendCancellableCoroutine { continuation ->
    continuation.invokeOnCancellation { call.cancel() }
    if (!continuation.isActive) return@suspendCancellableCoroutine
    call.enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (continuation.isActive) continuation.resume(null)
        }
        override fun onResponse(call: Call, response: Response) {
            val name = response.use {
                if (!continuation.isActive || !it.isSuccessful) return@use null
                try {
                    val body = it.body ?: return@use null
                    if (body.contentLength() > MAX_PLACE_NAME_BYTES) return@use null
                    val source = body.source()
                    source.request(MAX_PLACE_NAME_BYTES + 1)
                    if (source.buffer.size > MAX_PLACE_NAME_BYTES) return@use null
                    val fields = Json.parseToJsonElement(source.buffer.readUtf8()).jsonObject
                    listOf("city", "locality", "principalSubdivision").firstNotNullOfOrNull { key ->
                        (fields[key] as? JsonPrimitive)?.takeIf { value -> value.isString }
                            ?.content?.trim()?.takeIf(String::isNotBlank)
                    }
                } catch (_: Exception) { null }
            }
            if (continuation.isActive) continuation.resume(name)
        }
    })
}