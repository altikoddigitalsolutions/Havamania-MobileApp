package com.havamania

import kotlinx.serialization.json.*
import okhttp3.ResponseBody
import retrofit2.Response
import java.io.ByteArrayOutputStream

internal fun photoReadFailure(response: Response<*>): AssistantPhotoReadFailure {
    val code = runCatching {
        response.errorBody()?.use { body ->
            val buffer = ByteArray(8192)
            val count = body.byteStream().use { input ->
                var total = 0
                while (total < buffer.size) {
                    val n = input.read(buffer, total, buffer.size - total)
                    if (n < 0) break
                    total += n
                }
                total
            }
            val raw = if (count > 0) buffer.copyOf(count).toString(Charsets.UTF_8) else ""
            val json = Json.parseToJsonElement(raw).jsonObject
            json["error"]?.jsonPrimitive?.content
        }
    }.getOrNull()
    val retry = response.headers()["Retry-After"]?.toLongOrNull()?.coerceIn(0, 86400) ?: 0
    return when {
        response.code() == 404 && code == "not_found" -> AssistantPhotoReadFailure(PhotoReadProblem.NOT_FOUND, "Fotoğraf artık kullanılamıyor.")
        response.code() == 403 && code == "photo_access_blocked" -> AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "Fotoğrafı açmak için asistan izinlerini kontrol et.")
        response.code() == 401 || response.code() == 409 -> AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "Fotoğrafa erişmek için hesabını kontrol et.")
        response.code() in setOf(404, 405, 501) || code in setOf("photo_endpoint_unavailable", "not_configured", "bridge_auth_failed") ->
            AssistantPhotoReadFailure(PhotoReadProblem.UNAVAILABLE, "Fotoğraf görüntüleme hizmeti henüz hazır değil.")
        response.code() == 429 || code == "busy" -> AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Fotoğraf hizmeti yoğun. Biraz sonra tekrar dene.", retry.takeIf { it > 0 } ?: 5)
        else -> AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Fotoğraf alınamadı. Bağlantını kontrol edip tekrar dene.")
    }
}

internal suspend fun readHistoricalPhotoBody(body: ResponseBody, variant: String, checkActive: suspend () -> Unit): ByteArray = body.use {
    checkActive()
    val media = body.contentType()?.let { "${it.type}/${it.subtype}" }
    if (media !in setOf("image/jpeg", "image/png", "image/webp", "image/gif") || variant == "preview" && media != "image/webp")
        throw AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Fotoğraf yanıtı doğrulanamadı.")
    val limit = if (variant == "preview") 2 * 1024 * 1024 else 20 * 1024 * 1024
    if (body.contentLength() > limit) throw AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Fotoğraf görüntülenemeyecek kadar büyük.")
    val bytes = body.byteStream().use { input ->
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            checkActive()
            val count = input.read(buffer)
            checkActive()
            if (count < 0) break
            if (out.size() + count > limit) throw AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Fotoğraf görüntülenemeyecek kadar büyük.")
            out.write(buffer, 0, count)
        }
        out.toByteArray()
    }
    if (bytes.isEmpty()) throw AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Fotoğraf yanıtı boş.")
    checkActive()
    bytes
}
