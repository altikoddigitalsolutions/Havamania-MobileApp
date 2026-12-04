package com.havamania

import java.net.SocketTimeoutException
import kotlinx.coroutines.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class AssistantAskExchangeTest {
    private class Harness {
        var owner: String? = "A"
        var pending = false
        var health = false
        var personal = true
        val requests = mutableListOf<BackendChatbotAskRequest>()
        val tokens = mutableListOf<Boolean>()
        var refresh: suspend () -> String? = { "fresh-token" }
        var readPersonal: suspend () -> Boolean = { personal }
        var readHealth: suspend () -> Boolean = { health }
        var reply: suspend () -> Response<BackendChatbotAskResponse> = {
            if (requests.size == 1) Response.error(401, "{}".toResponseBody()) else success()
        }
        val original = BackendChatbotAskRequest(question = "Question", request_id = "request", conversation_id = "conversation",
            consent_version = 2, health_consent = true, health_consent_version = 3, tone = "samimi",
            personalization_enabled = true, selected_interests = listOf("migren", "kamp"),
            context = AssistantClientContext(city = "Ankara", trips = "A trip"), attachment_ids = listOf("photo"))
        suspend fun run() = assistantAskExchange("A", original, { owner }, token = {
            tokens += it; if (it) refresh() else "old-token"
        }, pendingWithdrawal = { pending }, healthBlocked = { readHealth() },
            personalizationEnabled = { readPersonal() }, send = { _, body -> requests += body; reply() })
    }
    companion object {
        private fun success() = Response.success(BackendChatbotAskResponse(answer = "OK", used_messages_today = 1,
            remaining_messages_today = 9, is_premium = false))
    }
    @Test fun healthWithdrawalDuringTokenRefreshFiltersSecondBodyWithoutChangingIdentity() = runBlocking {
        val h = Harness()
        val started = CompletableDeferred<Unit>(); val release = CompletableDeferred<Unit>()
        h.refresh = { started.complete(Unit); release.await(); "fresh-token" }
        val work = async { h.run() }
        started.await(); h.health = true; release.complete(Unit); assertTrue(work.await().isSuccessful)
        assertTrue(h.requests.first().health_consent)
        val second = h.requests.last()
        assertFalse(second.health_consent); assertNull(second.health_consent_version)
        assertEquals(listOf("kamp"), second.selected_interests)
        assertEquals(h.original.request_id, second.request_id); assertEquals(h.original.conversation_id, second.conversation_id)
        assertEquals(h.original.attachment_ids, second.attachment_ids)
    }
    @Test fun fullWithdrawalDuringRefreshPreventsSecondHttpCall() = runBlocking {
        val h = Harness().apply { refresh = { pending = true; "fresh-token" } }
        try { h.run(); fail("Withdrawal must stop send") } catch (_: AssistantConsentRequiredException) { }
        assertEquals(1, h.requests.size)
    }
    @Test fun personalizationOptoutDuringRefreshRemovesTripsInterestsAndHealth() = runBlocking {
        val h = Harness().apply { refresh = { personal = false; "fresh-token" } }
        h.run()
        val request = h.requests.last()
        assertFalse(request.personalization_enabled); assertFalse(request.health_consent)
        assertNull(request.selected_interests); assertNull(request.context?.trips)
        assertEquals("Ankara", request.context?.city)
    }
    @Test fun accountSwitchDuringRefreshCancelsInsteadOfSendingOldRequest() = runBlocking {
        val h = Harness().apply { refresh = { owner = "B"; "fresh-token" } }
        try { h.run(); fail("Old owner must be cancelled") } catch (_: CancellationException) { }
        assertEquals(1, h.requests.size)
    }
    @Test fun withdrawalWhileReadingPrivacyPreventsEvenFirstSend() = runBlocking {
        val h = Harness().apply { readPersonal = { pending = true; true } }
        try { h.run(); fail("Withdrawal must stop send") } catch (_: AssistantConsentRequiredException) { }
        assertTrue(h.requests.isEmpty())
    }
    @Test fun healthDecisionIsReadAfterSuspendingPersonalizationLookup() = runBlocking {
        val h = Harness().apply { readPersonal = { health = true; true } }
        h.run()
        assertTrue(h.requests.all { !it.health_consent && it.selected_interests == listOf("kamp") })
    }
    @Test fun responseAfterWithdrawalIsNotReturnedAsSuccessfulAnswer() = runBlocking {
        val h = Harness().apply { reply = { pending = true; success() } }
        try { h.run(); fail("Late answer must be discarded") } catch (_: AssistantConsentRequiredException) { }
        assertEquals(1, h.requests.size); assertEquals(listOf(false), h.tokens)
    }
    @Test fun responseAfterAccountChangeIsCancelled() = runBlocking {
        val h = Harness().apply { reply = { owner = "B"; success() } }
        try { h.run(); fail("Old answer must be discarded") } catch (_: CancellationException) { }
        assertEquals(1, h.requests.size)
    }
    @Test fun second401NeverStartsThirdCall() = runBlocking {
        val h = Harness().apply { reply = { Response.error(401, "{}".toResponseBody()) } }
        assertEquals(401, h.run().code()); assertEquals(2, h.requests.size)
        assertEquals(listOf(false, true), h.tokens); assertEquals(h.requests.first(), h.requests.last())
    }
    @Test fun timeoutNeverTriggersAutomaticRefreshOrRetry() = runBlocking {
        val h = Harness().apply { reply = { throw SocketTimeoutException() } }
        try { h.run(); fail("Timeout must propagate") } catch (_: SocketTimeoutException) { }
        assertEquals(1, h.requests.size); assertEquals(listOf(false), h.tokens)
    }
    @Test fun refreshedTokenUnavailableStopsBeforeSecondSend() = runBlocking {
        val h = Harness().apply { refresh = { null } }
        try { h.run(); fail("Token required") } catch (_: AssistantTokenUnavailable) { }
        assertEquals(1, h.requests.size)
    }
    @Test fun regrantCannotRestoreHealthFieldsRemovedFromFirstAttempt() = runBlocking {
        val h = Harness().apply { health = true; refresh = { health = false; "fresh-token" } }
        h.run()
        assertTrue(h.requests.all { !it.health_consent && it.selected_interests == listOf("kamp") })
    }
}
