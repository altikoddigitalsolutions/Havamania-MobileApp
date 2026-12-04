package com.havamania

import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.*
import okhttp3.MediaType
import okhttp3.ResponseBody
import okio.Buffer
import okio.BufferedSource
import okio.ForwardingSource
import okio.buffer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class AssistantPhotoExchangeTest {
    private class Body : ResponseBody() {
        var closed = false
        private val stream = object : ForwardingSource(Buffer().writeUtf8("fixture")) {
            override fun close() { closed = true; super.close() }
        }.buffer()
        override fun contentType(): MediaType? = null
        override fun contentLength() = 7L
        override fun source(): BufferedSource = stream
    }
    private class Harness {
        var owner: String? = "A"
        var pending = false
        var readPending: suspend () -> Boolean = { pending }
        val refreshes = mutableListOf<Boolean>()
        val headers = mutableListOf<String>()
        val unauthorized = Body()
        val photo = Body()
        var refresh: suspend () -> String = { "Bearer fresh" }
        var reply: suspend () -> Response<ResponseBody> = {
            if (headers.size == 1) Response.error(401, unauthorized) else Response.success(photo)
        }
        suspend fun run() = assistantPhotoExchange(authorization = {
            refreshes += it; if (it) refresh() else "Bearer old"
        }, checkAccess = {
            validateAssistantPhotoAccess("A", { owner }, { readPending() },
                { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "blocked") })
        }, send = { headers += it; reply() })
    }
    @Test fun unauthorizedBodyClosesAndAcceptedPhotoRemainsOwnedByCaller() = runBlocking {
        val h = Harness()
        val response = h.run()
        assertTrue(h.unauthorized.closed); assertFalse(h.photo.closed)
        assertEquals(listOf(false, true), h.refreshes)
        assertEquals(listOf("Bearer old", "Bearer fresh"), h.headers)
        response.body()!!.close(); assertTrue(h.photo.closed)
    }
    @Test fun pendingWithdrawalOnFirst401StopsBeforeRefreshingToken() = runBlocking {
        val h = Harness().apply { reply = { pending = true; Response.error(401, unauthorized) } }
        try { h.run(); fail("Withdrawal must stop") } catch (_: AssistantPhotoReadFailure) { }
        assertEquals(1, h.headers.size); assertEquals(listOf(false), h.refreshes)
        assertTrue(h.unauthorized.closed)
    }
    @Test fun withdrawalDuringRefreshPreventsSecondHttpCall() = runBlocking {
        val h = Harness().apply { refresh = { pending = true; "Bearer fresh" } }
        try { h.run(); fail("Withdrawal must stop") } catch (_: AssistantPhotoReadFailure) { }
        assertEquals(1, h.headers.size); assertTrue(h.unauthorized.closed)
    }
    @Test fun ownerChangeDuringRefreshIsCancellationNotGenericFailure() = runBlocking {
        val h = Harness().apply { refresh = { owner = "B"; "Bearer fresh" } }
        try { h.run(); fail("Old owner must stop") } catch (_: CancellationException) { }
        assertEquals(1, h.headers.size); assertTrue(h.unauthorized.closed)
    }
    @Test fun latePhotoAfterAccountChangeIsClosedBeforeBeingReturned() = runBlocking {
        val h = Harness().apply { reply = { owner = "B"; Response.success(photo) } }
        try { h.run(); fail("Old photo must stop") } catch (_: CancellationException) { }
        assertTrue(h.photo.closed); assertEquals(1, h.headers.size)
    }
    @Test fun latePhotoAfterWithdrawalIsClosedBeforeBeingReturned() = runBlocking {
        val h = Harness().apply { reply = { pending = true; Response.success(photo) } }
        try { h.run(); fail("Photo must stop") } catch (e: AssistantPhotoReadFailure) { assertEquals(PhotoReadProblem.BLOCKED, e.problem) }
        assertTrue(h.photo.closed)
    }
    @Test fun ownerIsRecheckedAfterSuspendingPrivacyLookup() = runBlocking {
        val h = Harness().apply { readPending = { owner = "B"; false } }
        try { h.run(); fail("Old owner must stop") } catch (_: CancellationException) { }
        assertTrue(h.headers.isEmpty()); assertTrue(h.refreshes.isEmpty())
    }
    @Test fun second401IsReturnedWithoutThirdAttempt() = runBlocking {
        val h = Harness()
        val second = Body()
        h.reply = { Response.error(401, if (h.headers.size == 1) h.unauthorized else second) }
        val response = h.run()
        assertEquals(401, response.code()); assertEquals(2, h.headers.size)
        assertTrue(h.unauthorized.closed); assertFalse(second.closed)
        response.errorBody()!!.close(); assertTrue(second.closed)
    }
    @Test fun timeoutDoesNotAutomaticallyRetryUpload() = runBlocking {
        val h = Harness().apply { reply = { throw SocketTimeoutException() } }
        try { h.run(); fail("Timeout expected") } catch (_: SocketTimeoutException) { }
        assertEquals(1, h.headers.size); assertEquals(listOf(false), h.refreshes)
    }
    @Test fun failedTokenRefreshKeepsFirst401ClosedAndDoesNotSendAgain() = runBlocking {
        val h = Harness().apply { refresh = { throw IOException("fixture token failure") } }
        try { h.run(); fail("Token failure expected") } catch (_: IOException) { }
        assertEquals(1, h.headers.size); assertTrue(h.unauthorized.closed)
    }
    @Test fun uploadReceiptUsesSameFenceAndPreservesConsentRequiredClassification() = runBlocking {
        var pending = false
        var calls = 0
        try {
            assistantPhotoExchange(authorization = { "Bearer token" }, checkAccess = {
                validateAssistantPhotoAccess("A", { "A" }, { pending }, { AssistantConsentRequiredException() })
            }, send = { _: String -> calls++; pending = true; Response.success("receipt") })
            fail("Receipt must not escape")
        } catch (_: AssistantConsentRequiredException) { }
        assertEquals(1, calls)
    }
}
