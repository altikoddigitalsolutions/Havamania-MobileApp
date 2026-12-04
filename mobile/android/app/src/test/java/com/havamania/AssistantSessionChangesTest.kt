package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class AssistantSessionChangesTest {
    @Test fun initialAndRepeatedSameOwnerNotificationsDoNotCancelInFlightWork() = runBlocking {
        var owner = "A"
        var changes = 0
        val release = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        var finished = false
        val tasks = AccountTaskScope(this) { owner }
        val sessions = AssistantSessionChanges(owner) { changes++; tasks.reset() }
        try {
            tasks.launch { started.complete(Unit); release.await(); finished = true }
            started.await()
            sessions.update("A"); sessions.update("A")
            release.complete(Unit); yield()
            assertEquals(0, changes); assertTrue(finished)
        } finally { tasks.close() }
    }
    @Test fun actualSwitchCancelsOldWorkAndReturningToSameUidIsANewSession() = runBlocking {
        var owner = "A"
        val changes = mutableListOf<String>()
        val started = CompletableDeferred<Unit>()
        val cancelled = CompletableDeferred<Unit>()
        val tasks = AccountTaskScope(this) { owner }
        val sessions = AssistantSessionChanges(owner) { changes += it; tasks.reset() }
        try {
            tasks.launch { started.complete(Unit); try { awaitCancellation() } finally { cancelled.complete(Unit) } }
            started.await(); owner = "B"; sessions.update(owner); cancelled.await()
            sessions.update("B"); owner = "A"; sessions.update(owner); sessions.update("A")
            owner = "legacy"; sessions.update(owner); sessions.update(owner)
            assertEquals(listOf("B", "A", "legacy"), changes)
        } finally { tasks.close() }
    }
    @Test fun repeatedNotificationCannotResetPendingConsentButActualSwitchDoes() = runBlocking {
        var owner = "A"
        val release = CompletableDeferred<Unit>()
        val doc = AssistantConsentDocument(1, "Test", "a".repeat(64), accepted = true)
        val consent = AssistantConsentController(this, { owner }, object : AssistantConsentGateway {
            override suspend fun load(owner: String) = doc
            override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean) = doc
            override suspend fun revoke(owner: String) { release.await() }
        })
        val sessions = AssistantSessionChanges(owner) { consent.reset() }
        try {
            consent.open(); yield(); consent.revoke(); yield(); consent.dismiss()
            sessions.update(owner)
            assertTrue(consent.state.value.busy); assertTrue(consent.state.value.withdrawalPending)
            assertFalse(consent.state.value.visible); assertFalse(consent.state.value.allowed)
            owner = "B"; sessions.update(owner)
            assertFalse(consent.state.value.busy); assertNull(consent.state.value.document)
            release.complete(Unit); yield()
            assertNull(consent.state.value.notice); assertFalse(consent.state.value.allowed)
        } finally { release.complete(Unit); consent.close() }
    }
}
