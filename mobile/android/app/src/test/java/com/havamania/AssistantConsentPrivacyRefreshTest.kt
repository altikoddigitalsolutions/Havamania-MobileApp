package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class AssistantConsentPrivacyRefreshTest {
    private val doc = AssistantConsentDocument(1, "Test", "a".repeat(64), accepted = true)
    private class Gateway(private val doc: AssistantConsentDocument) : AssistantConsentGateway {
        var loads = 0; var saves = 0; var revokes = 0
        var load: suspend (Int) -> AssistantConsentDocument = { doc }
        var save: suspend () -> AssistantConsentDocument = { doc }
        var revoke: suspend () -> Unit = {}
        override suspend fun load(owner: String): AssistantConsentDocument { loads++; return load(loads) }
        override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean): AssistantConsentDocument { saves++; return save() }
        override suspend fun revoke(owner: String) { revokes++; revoke() }
    }
    @Test fun reapprovalRefreshesHiddenPendingWindowOnceWithoutReopeningIt() = runBlocking {
        val gateway = Gateway(doc).apply { load = { if (it == 1) throw AssistantWithdrawalPendingException() else doc } }
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); assertTrue(controller.state.value.withdrawalPending)
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(true, 1)); controller.dismiss()
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(false, 1)); yield()
            assertTrue(controller.state.value.allowed); assertFalse(controller.state.value.visible)
            assertFalse(controller.state.value.withdrawalPending); assertNull(controller.state.value.retry)
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(false, 1)); yield()
            assertEquals(2, gateway.loads)
        } finally { controller.close() }
    }
    @Test fun visibleWindowStaysVisibleWithFreshDocument() = runBlocking {
        val gateway = Gateway(doc).apply { load = { if (it == 1) throw AssistantWithdrawalPendingException() else doc.copy(version = 2) } }
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(true, 1))
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(false, 1)); yield()
            assertTrue(controller.state.value.allowed); assertTrue(controller.state.value.visible)
            assertEquals(2, controller.state.value.document?.version)
        } finally { controller.close() }
    }
    @Test fun lateNonCooperativeOldLoadCannotRestorePendingError() = runBlocking {
        val old = CompletableDeferred<Unit>()
        val gateway = Gateway(doc).apply { load = { if (it == 1) withContext(NonCancellable) { old.await(); throw AssistantWithdrawalPendingException() } else doc } }
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(true, 1))
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(false, 1)); yield()
            assertTrue(controller.state.value.allowed)
            old.complete(Unit); yield(); yield()
            assertTrue(controller.state.value.allowed); assertFalse(controller.state.value.withdrawalPending)
            assertNull(controller.state.value.error); assertEquals(2, gateway.loads)
        } finally { old.complete(Unit); controller.close() }
    }
    @Test fun ownSaveIsNotCancelledOrReloadedByItsPrivacyNotification() = runBlocking {
        val saved = CompletableDeferred<AssistantConsentDocument>()
        val gateway = Gateway(doc).apply { save = { saved.await() } }
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(true, 1))
            controller.save(false); yield()
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(false, 1))
            assertTrue(controller.state.value.busy)
            saved.complete(doc); yield()
            assertTrue(controller.state.value.allowed); assertFalse(controller.state.value.visible)
            assertEquals(1, gateway.loads); assertEquals(1, gateway.saves)
        } finally { saved.complete(doc); controller.close() }
    }
    @Test fun lateOwnSaveNotificationDoesNotIssueAnotherLoadButOtherOwnerIsIgnored() = runBlocking {
        val gateway = Gateway(doc)
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(true, 2))
            controller.save(false); yield()
            assertTrue(controller.state.value.allowed)
            controller.onPhotoPrivacy("B", AssistantPhotoPrivacy(false, 9))
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(false, 2)); yield()
            assertEquals(1, gateway.loads); assertTrue(controller.state.value.allowed)
        } finally { controller.close() }
    }
    @Test fun restoreDuringRevokeWaitsForOperationThenRefreshes() = runBlocking {
        val revoked = CompletableDeferred<Unit>()
        val gateway = Gateway(doc).apply { revoke = { revoked.await() } }
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); controller.revoke(); yield()
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(true, 1))
            controller.onPhotoPrivacy("A", AssistantPhotoPrivacy(false, 1))
            assertEquals(1, gateway.loads); assertTrue(controller.state.value.busy)
            revoked.complete(Unit); yield(); yield()
            assertTrue(controller.state.value.allowed); assertFalse(controller.state.value.withdrawalPending)
            assertEquals(1, gateway.revokes); assertEquals(2, gateway.loads)
        } finally { revoked.complete(Unit); controller.close() }
    }
}
