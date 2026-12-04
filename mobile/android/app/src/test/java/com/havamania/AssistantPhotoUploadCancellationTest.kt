package com.havamania

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.net.InetAddress
import java.net.ServerSocket
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit

/** Real multipart upload, controlled server acknowledgement; never contacts the production backend. */
class AssistantPhotoUploadCancellationTest {
    private class Server : AutoCloseable {
        private val server = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        val received = CompletableDeferred<Unit>()
        val release = CountDownLatch(1)
        val calls = AtomicInteger()
        val call = AtomicReference<okhttp3.Call>()
        val client = OkHttpClient.Builder().retryOnConnectionFailure(false).readTimeout(30, TimeUnit.SECONDS)
            .eventListener(object : okhttp3.EventListener() {
                override fun callStart(current: okhttp3.Call) { calls.incrementAndGet(); call.set(current) }
            }).build()
        val api = Retrofit.Builder().baseUrl("http://127.0.0.1:${server.localPort}/").client(client)
            .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
            .build().create(BackendChatbotService::class.java)
        private val worker = thread(isDaemon = true, name = "upload-local-http") {
            try {
                server.accept().use { socket ->
                    socket.soTimeout = 5000
                    val input = socket.getInputStream(); val header = StringBuilder()
                    while (!header.endsWith("\r\n\r\n")) {
                        val byte = input.read(); check(byte >= 0 && header.length < 65536); header.append(byte.toChar())
                    }
                    check(header.startsWith("POST /v1/chatbot/attachments HTTP/1.1"))
                    val length = Regex("Content-Length: (\\d+)", RegexOption.IGNORE_CASE).find(header)!!.groupValues[1].toInt()
                    val buffer = ByteArray(4096); var remaining = length
                    while (remaining > 0) { val n = input.read(buffer, 0, minOf(buffer.size, remaining)); check(n > 0); remaining -= n }
                    received.complete(Unit)
                    release.await(15, TimeUnit.SECONDS)
                    val body = """{"attachment_id":"${UUID.randomUUID()}","media_type":"image/jpeg","size":3}""".toByteArray()
                    socket.getOutputStream().apply {
                        write("HTTP/1.1 201 Created\r\nContent-Type: application/json\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray())
                        write(body); flush()
                    }
                }
            } catch (error: Throwable) { if (!received.isCompleted) received.completeExceptionally(error) }
        }
        override fun close() {
            client.dispatcher.cancelAll(); release.countDown(); server.close(); worker.join(2000)
            client.dispatcher.executorService.shutdownNow(); client.connectionPool.evictAll()
        }
    }
    private val photos = listOf(AssistantPhoto(bytes = byteArrayOf(1, 2, 3)), AssistantPhoto(bytes = byteArrayOf(4, 5, 6)))
    @Test fun withdrawalResetCancelsRealUploadBeforeReceiptOrNextPhoto() = runBlocking {
        Server().use { server ->
            val blocked = AtomicBoolean(); val done = CompletableDeferred<Unit>()
            var uploaded = 0; var committed = 0; var asked = 0; var successes = 0; var errors = 0
            val runner = AssistantTaskRunner(this, { "A" }, {})
            suspend fun checkAccess() {
                currentCoroutineContext().ensureActive()
                if (blocked.get()) throw CancellationException("withdrawn")
            }
            try {
                assertTrue(runner.start(operation = {
                    try {
                        val ids = uploadAssistantPhotoBatch(2, emptyList(), photos, upload = { photo ->
                            uploaded++
                            val response = assistantPhotoExchange({ "Bearer local-test" }, { checkAccess() },
                                { requestAssistantPhoto(server.api, it, photo.bytes) })
                            assistantPhotoReceiptId(response.body())
                        }, onUploaded = { _, _ -> committed++ }, checkAccess = { checkAccess() })
                        asked++; ids
                    } finally { done.complete(Unit) }
                }, onSuccess = { successes++ }, onError = { errors++ }))
                withTimeout(5000) { server.received.await() }
                blocked.set(true); runner.reset()
                withTimeout(3000) { done.await() }
                assertTrue(server.call.get().isCanceled())
                assertEquals(1, uploaded); assertEquals(1, server.calls.get())
                assertEquals(0, committed); assertEquals(0, asked); assertEquals(0, successes); assertEquals(0, errors)
            } finally { runner.reset() }
        }
    }
    @Test fun lateRealServerAcknowledgementAfterWithdrawalCannotStartAsk() = runBlocking {
        Server().use { server ->
            val blocked = AtomicBoolean(); var rejected = false; var committed = 0; var asked = 0
            suspend fun checkAccess() {
                currentCoroutineContext().ensureActive()
                if (blocked.get()) throw CancellationException("withdrawn")
            }
            val task = launch {
                try {
                    uploadAssistantPhotoBatch(2, emptyList(), photos, upload = { photo ->
                        val response = assistantPhotoExchange({ "Bearer local-test" }, { checkAccess() },
                            { requestAssistantPhoto(server.api, it, photo.bytes) })
                        assistantPhotoReceiptId(response.body())
                    }, onUploaded = { _, _ -> committed++ }, checkAccess = { checkAccess() })
                    asked++
                } catch (_: CancellationException) { rejected = true }
            }
            try {
                withTimeout(5000) { server.received.await() }
                blocked.set(true); server.release.countDown()
                withTimeout(3000) { task.join() }
                assertTrue(rejected); assertEquals(0, committed); assertEquals(0, asked); assertEquals(1, server.calls.get())
            } finally { task.cancelAndJoin() }
        }
    }
}
