package com.havamania

import java.net.SocketTimeoutException
import kotlinx.coroutines.*
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class AssistantPhotoReadRetryTest {
    private fun failure(status: Int = 503, retry: String? = "1"): Response<String> {
        val raw = okhttp3.Response.Builder().request(Request.Builder().url("https://example.invalid").build())
            .protocol(Protocol.HTTP_1_1).code(status).message("busy")
        if (retry != null) raw.header("Retry-After", retry)
        return Response.error("""{"error":"busy"}""".toResponseBody(), raw.build())
    }
    @Test fun retriesOnceWithRequestedDelay() = runBlocking {
        var calls = 0
        val waits = mutableListOf<Long>()
        val result = readAssistantPhotoWithRetry({}, { if (++calls == 1) failure() else Response.success("photo") }, { waits += it })
        assertEquals("photo", result.body()); assertEquals(2, calls); assertEquals(listOf(1000L), waits)
    }
    @Test fun secondBusyResponseNeverLoops() = runBlocking {
        var calls = 0
        try { readAssistantPhotoWithRetry({}, { calls++; failure() }, {}) ; fail() }
        catch (_: AssistantPhotoReadFailure) { assertEquals(2, calls) }
    }
    @Test fun ownerChangeWhileWaitingStopsSecondRequest() = runBlocking {
        var owner = "A"; var calls = 0
        try {
            readAssistantPhotoWithRetry({ validateAssistantPhotoAccess("A", { owner }, { false }, { IllegalStateException() }) },
                { calls++; failure() }, { owner = "B" }); fail()
        } catch (_: CancellationException) { assertEquals(1, calls) }
    }
    @Test fun withdrawalWhileWaitingStopsSecondRequest() = runBlocking {
        var pending = false; var calls = 0
        try {
            readAssistantPhotoWithRetry({ validateAssistantPhotoAccess("A", { "A" }, { pending },
                { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "blocked") }) },
                { calls++; failure() }, { pending = true }); fail()
        } catch (e: AssistantPhotoReadFailure) { assertEquals(PhotoReadProblem.BLOCKED, e.problem); assertEquals(1, calls) }
    }
    @Test fun cancellationDuringRealDelayStopsRequest() = runBlocking {
        val waiting = CompletableDeferred<Unit>(); var calls = 0
        val task = launch {
            readAssistantPhotoWithRetry({}, { calls++; failure() }, { waiting.complete(Unit); delay(30_000) })
        }
        waiting.await(); task.cancelAndJoin(); assertEquals(1, calls)
    }
    @Test fun invalidOrLongDelayAndOtherStatusesDoNotRetry() = runBlocking {
        for ((status, retry) in listOf(503 to "31", 503 to "0", 503 to "invalid", 503 to null, 429 to "1", 500 to "1")) {
            var calls = 0; var waits = 0
            try { readAssistantPhotoWithRetry({}, { calls++; failure(status, retry) }, { waits++ }); fail() }
            catch (_: AssistantPhotoReadFailure) { assertEquals(1, calls); assertEquals(0, waits) }
        }
    }
    @Test fun timeoutIsNotAutomaticallyRetried() = runBlocking {
        var calls = 0
        try { readAssistantPhotoWithRetry<String>({}, { calls++; throw SocketTimeoutException() }, {}); fail() }
        catch (_: SocketTimeoutException) { assertEquals(1, calls) }
    }
}
