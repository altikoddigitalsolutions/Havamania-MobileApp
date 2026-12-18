package com.havamania

import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlinx.coroutines.*
import okhttp3.*
import org.junit.Assert.*
import org.junit.Test

class PlaceNameNetworkTest {
    private class Server(val status: Int = 200, val body: String = "{}", val stall: Int = 0, val declareLength: Boolean = true, val declaredLength: Int? = null) : AutoCloseable {
        private val listener = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        val ready = CompletableDeferred<Unit>()
        private val release = CountDownLatch(1)
        val url = "http://127.0.0.1:${listener.localPort}/"
        private val worker = thread(isDaemon = true, name = "place-name-local-http") {
            runCatching {
                listener.accept().use { socket ->
                    socket.soTimeout = 5000
                    val reader = socket.getInputStream().bufferedReader()
                    while (!reader.readLine().isNullOrEmpty()) { }
                    val output = socket.getOutputStream()
                    if (stall != 1) {
                        val bytes = body.toByteArray(Charsets.UTF_8)
                        val length = if (stall == 2) bytes.size + 10000 else bytes.size
                        val lengthHeader = if (declareLength) "Content-Length: ${declaredLength ?: length}\r\n" else ""
                        output.write("HTTP/1.1 $status Test\r\n${lengthHeader}Connection: close\r\n\r\n".toByteArray())
                        output.write(bytes); output.flush()
                    }
                    ready.complete(Unit)
                    if (stall != 0) release.await(10, TimeUnit.SECONDS)
                }
            }
        }
        override fun close() { release.countDown(); listener.close(); worker.join(2000) }
    }
    @Test fun cancellationClosesRealRequestWhileWaitingForHeadersOrBody() = runBlocking {
        for (stall in 1..2) Server(stall = stall).use { server ->
            val failed = CompletableDeferred<Unit>()
            val client = OkHttpClient.Builder().readTimeout(30, TimeUnit.SECONDS)
                .eventListener(object : EventListener() {
                    override fun callFailed(call: Call, ioe: java.io.IOException) { failed.complete(Unit) }
                }).build()
            try {
                val call = client.newCall(Request.Builder().url(server.url).build())
                val job = launch { readNetworkPlaceName(call); fail("Cancelled request must not return a name") }
                withTimeout(5000) { server.ready.await() }
                withTimeout(3000) { job.cancelAndJoin(); failed.await() }
                assertTrue(job.isCancelled); assertTrue(call.isCanceled())
            } finally { client.dispatcher.executorService.shutdownNow(); client.connectionPool.evictAll() }
        }
    }
    @Test fun successfulResponseKeepsCityLocalityProvincePriority() = runBlocking {
        for ((body, expected) in listOf(
            """{"city":"İzmir","locality":"Konak","principalSubdivision":"Ege"}""" to "İzmir",
            """{"city":" ","locality":"Konak"}""" to "Konak",
            """{"city":null,"principalSubdivision":"İzmir"}""" to "İzmir")) {
            Server(body = body).use { server ->
                val call = PlaceNameNetwork.client.newCall(Request.Builder().url(server.url).build())
                assertEquals(expected, withTimeout(5000) { readNetworkPlaceName(call) })
            }
        }
    }
    @Test fun invalidJsonAndHttpFailureReturnNoName() = runBlocking {
        for ((status, body) in listOf(200 to "bad json", 503 to "{}", 200 to "{}")) {
            Server(status, body).use { server ->
                val call = PlaceNameNetwork.client.newCall(Request.Builder().url(server.url).build())
                assertNull(withTimeout(5000) { readNetworkPlaceName(call) })
            }
        }
    }
    @Test fun unexpectedFieldTypesAreSkippedAndNamesAreTrimmed() = runBlocking {
        for ((body, expected) in listOf(
            """{"city":123,"locality":"  Konak  "}""" to "Konak",
            """{"city":true,"locality":[],"principalSubdivision":" İzmir "}""" to "İzmir",
            """{"city":{},"locality":false,"principalSubdivision":123}""" to null,
            "[]" to null)) {
            Server(body = body).use { server ->
                val call = PlaceNameNetwork.client.newCall(Request.Builder().url(server.url).build())
                assertEquals(expected, withTimeout(5000) { readNetworkPlaceName(call) })
            }
        }
    }
    @Test fun oversizedBodyIsRejectedWithAndWithoutContentLength() = runBlocking {
        val body = """{"city":"İzmir"}""" + " ".repeat(MAX_PLACE_NAME_BYTES.toInt())
        for (declare in listOf(true, false)) Server(body = body, declareLength = declare).use { server ->
            val call = PlaceNameNetwork.client.newCall(Request.Builder().url(server.url).build())
            assertNull(withTimeout(5000) { readNetworkPlaceName(call) })
        }
    }
    @Test fun excessiveDeclaredLengthDoesNotWaitForRemainingBody() = runBlocking {
        Server(stall = 2, declaredLength = 10_000_000).use { server ->
            val call = PlaceNameNetwork.client.newCall(Request.Builder().url(server.url).build())
            assertNull(withTimeout(3000) { readNetworkPlaceName(call) })
        }
    }
}