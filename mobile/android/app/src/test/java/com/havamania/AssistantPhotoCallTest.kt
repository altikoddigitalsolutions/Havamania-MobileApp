package com.havamania

import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.EventListener
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Streaming

class AssistantPhotoCallTest {
    interface Api {
        @Streaming @GET("photo") fun read(): Call<ResponseBody>
    }
    private class Server(private val stall: Boolean) : AutoCloseable {
        val listener = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        private val release = java.util.concurrent.CountDownLatch(1)
        private val worker = thread(isDaemon = true, name = "photo-local-http") {
            runCatching {
                listener.accept().use { socket ->
                    socket.soTimeout = 5000
                    val reader = socket.getInputStream().bufferedReader()
                    while (!reader.readLine().isNullOrEmpty()) { }
                    val output = socket.getOutputStream()
                    val size = if (stall) 100_000 else 4
                    output.write("HTTP/1.1 200 OK\r\nContent-Type: image/webp\r\nContent-Length: $size\r\nConnection: close\r\n\r\n".toByteArray())
                    output.write(if (stall) byteArrayOf(1) else byteArrayOf(1, 2, 3, 4)); output.flush()
                    if (stall) release.await(15, TimeUnit.SECONDS)
                }
            }
        }
        fun call(client: OkHttpClient): Call<ResponseBody> = Retrofit.Builder()
            .baseUrl("http://127.0.0.1:${listener.localPort}/").client(client).build().create(Api::class.java).read()
        override fun close() { release.countDown(); listener.close(); worker.join(2000) }
    }
    @Test fun cancellationClosesStalledRealHttpReadAndReleasesPermit() = runBlocking {
        Server(true).use { server ->
            val reading = CompletableDeferred<Unit>()
            val client = OkHttpClient.Builder().readTimeout(30, TimeUnit.SECONDS).build()
            try {
                val call = server.call(client)
                val permits = Semaphore(1)
                var checks = 0
                val task = launch(Dispatchers.IO) { permits.withPermit { readCancellableAssistantPhoto(call, "preview") {
                    currentCoroutineContext().ensureActive()
                    if (++checks == 4) reading.complete(Unit) // first chunk has returned
                } } }
                withTimeout(5000) { reading.await() }
                delay(100)
                assertFalse(task.isCompleted)
                withTimeout(3000) { task.cancelAndJoin() }
                assertTrue(task.isCancelled); assertTrue(call.isCanceled); assertEquals(1, permits.availablePermits)
            } finally { client.dispatcher.executorService.shutdownNow(); client.connectionPool.evictAll() }
        }
    }
    @Test fun successfulRealHttpReadPreservesBytesAndClosesCall() = runBlocking {
        Server(false).use { server ->
            val client = OkHttpClient()
            try {
                val call = server.call(client)
                val result = withTimeout(5000) { readCancellableAssistantPhoto(call, "preview") {} }
                assertArrayEquals(byteArrayOf(1, 2, 3, 4), result.body()); assertTrue(call.isCanceled)
            } finally { client.dispatcher.executorService.shutdownNow(); client.connectionPool.evictAll() }
        }
    }
}
