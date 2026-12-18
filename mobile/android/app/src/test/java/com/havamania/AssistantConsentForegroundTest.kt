package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class AssistantConsentForegroundTest {
    private val document = AssistantConsentDocument(1, "Test", "a".repeat(64), accepted = true)
    private class Gateway(var document: AssistantConsentDocument) : AssistantConsentGateway {
        var loads = 0
        var result: CompletableDeferred<AssistantConsentDocument>? = null
        override suspend fun load(owner: String): AssistantConsentDocument { loads++; return result?.await() ?: document }
        override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean) = result?.await() ?: document
        override suspend fun revoke(owner: String) { result?.await() }
    }
    @Test fun firstForegroundDoesNotDuplicateBootstrap() = runBlocking {
        val gateway = Gateway(document)
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.load(); yield(); controller.onForeground(); yield()
            assertEquals(1, gateway.loads)
            controller.onForeground(); yield()
            assertEquals(2, gateway.loads)
            assertTrue(controller.state.value.allowed)
            assertFalse(controller.state.value.visible)
        } finally { controller.close() }
    }
    @Test fun refreshBlocksNewSendAndRetainsDocumentUntilRemoteDenial() = runBlocking {
        val gateway = Gateway(document)
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.load(); yield(); controller.onForeground()
            gateway.result = CompletableDeferred()
            controller.onForeground(); yield()
            assertTrue(controller.state.value.busy)
            assertFalse(controller.state.value.allowed)
            assertEquals(document, controller.state.value.document)
            gateway.result!!.complete(document.copy(accepted = false)); yield()
            assertFalse(controller.state.value.allowed)
            assertFalse(controller.state.value.visible)
            assertFalse(controller.state.value.withdrawalPending)
        } finally { gateway.result?.complete(document); controller.close() }
    }
    @Test fun activeSaveIsNotCancelledByForeground() = runBlocking {
        val gateway = Gateway(document)
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); controller.onForeground()
            gateway.result = CompletableDeferred()
            controller.save(false); yield(); controller.onForeground(); yield()
            assertEquals(1, gateway.loads)
            assertEquals(ConsentOperation.SAVE, controller.state.value.operation)
            gateway.result!!.complete(document); yield()
            assertTrue(controller.state.value.allowed)
        } finally { gateway.result?.complete(document); controller.close() }
    }
    @Test fun activeRevokeIsNotCancelledByForeground() = runBlocking {
        val gateway = Gateway(document)
        val controller = AssistantConsentController(this, { "A" }, gateway)
        try {
            controller.open(); yield(); controller.onForeground()
            gateway.result = CompletableDeferred()
            controller.revoke(); yield(); controller.onForeground(); yield()
            assertEquals(1, gateway.loads)
            assertEquals(ConsentOperation.REVOKE, controller.state.value.operation)
            gateway.result!!.complete(document); yield()
            assertFalse(controller.state.value.allowed)
        } finally { gateway.result?.complete(document); controller.close() }
    }
    @Test fun guestDoesNotLoadOnForeground() = runBlocking {
        val gateway = Gateway(document)
        val controller = AssistantConsentController(this, { "legacy" }, gateway)
        try {
            controller.onForeground(); controller.onForeground(); yield()
            assertEquals(0, gateway.loads)
        } finally { controller.close() }
    }
    @Test fun ownerChangeCannotRetainPreviousDocument() = runBlocking {
        var owner = "A"
        val gateway = Gateway(document)
        val controller = AssistantConsentController(this, { owner }, gateway)
        try {
            controller.load(); yield(); controller.onForeground()
            owner = "B"; gateway.result = CompletableDeferred()
            controller.onForeground(); yield()
            assertNull(controller.state.value.document)
            gateway.result!!.complete(document.copy(accepted = false)); yield()
            assertFalse(controller.state.value.allowed)
        } finally { gateway.result?.complete(document); controller.close() }
    }
}
