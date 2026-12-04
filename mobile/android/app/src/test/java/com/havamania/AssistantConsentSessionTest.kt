package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class AssistantConsentSessionTest {
    private val doc = AssistantConsentDocument(1, "Test", "a".repeat(64), accepted = true)
    @Test fun unchangedAuthNotificationDoesNotCancelInitialLoadOrStartAnotherRequest() = runBlocking {
        val release = CompletableDeferred<AssistantConsentDocument>()
        var loads = 0
        val controller = AssistantConsentController(this, { "A" }, object : AssistantConsentGateway {
            override suspend fun load(owner: String): AssistantConsentDocument { loads++; return release.await() }
            override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean) = doc
            override suspend fun revoke(owner: String) = Unit
        })
        try {
            controller.onAuthChanged(); controller.open(); yield()
            controller.onAuthChanged(); controller.dismiss(); controller.onAuthChanged(); controller.open(); yield()
            assertEquals(1, loads); assertTrue(controller.state.value.busy)
            release.complete(doc); yield()
            assertTrue(controller.state.value.allowed); assertTrue(controller.state.value.visible)
        } finally { release.complete(doc); controller.close() }
    }
    @Test fun unchangedAuthCannotDropHiddenPendingWithdrawalOrReplayIt() = runBlocking {
        val release = CompletableDeferred<Unit>()
        var revokes = 0
        val controller = AssistantConsentController(this, { "A" }, object : AssistantConsentGateway {
            override suspend fun load(owner: String) = doc
            override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean) = doc
            override suspend fun revoke(owner: String) { revokes++; release.await(); throw IOException("offline") }
        })
        try {
            controller.open(); yield(); controller.revoke(); yield(); controller.dismiss()
            controller.onAuthChanged(); controller.onAuthChanged()
            assertTrue(controller.state.value.busy); assertTrue(controller.state.value.withdrawalPending)
            assertFalse(controller.state.value.visible); assertFalse(controller.state.value.allowed)
            release.complete(Unit); yield()
            controller.onAuthChanged(); controller.open()
            assertEquals(1, revokes); assertEquals(ConsentRetry.REVOKE, controller.state.value.retry)
            assertTrue(controller.state.value.visible); assertFalse(controller.state.value.allowed)
        } finally { release.complete(Unit); controller.close() }
    }
    @Test fun actualAccountChangeDiscardsNonCooperativeOldResponse() = runBlocking {
        var owner = "A"
        val release = CompletableDeferred<AssistantConsentDocument>()
        val controller = AssistantConsentController(this, { owner }, object : AssistantConsentGateway {
            override suspend fun load(owner: String) = if (owner == "A") withContext(NonCancellable) { release.await() } else doc.copy(accepted = false)
            override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean) = doc
            override suspend fun revoke(owner: String) = Unit
        })
        try {
            controller.open(); yield(); owner = "B"; controller.onAuthChanged()
            assertNull(controller.state.value.document); assertFalse(controller.state.value.visible)
            controller.open(); yield(); release.complete(doc); yield(); yield()
            assertFalse(controller.state.value.allowed); assertEquals(false, controller.state.value.document?.accepted)
            owner = "legacy"; controller.onAuthChanged(); assertNull(controller.state.value.document)
        } finally { release.complete(doc); controller.close() }
    }
}
