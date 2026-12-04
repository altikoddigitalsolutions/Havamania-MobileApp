package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class HistoryConflictRecoveryControllerTest {
    private val local = AiHistoryEntity(id = "record", userId = "A", updatedAt = 200, pendingUpload = true)
    private val remote = local.copy(updatedAt = 150, pendingUpload = false)
    private val review = HistoryConflictReview(local, remote)
    @Test fun lostAckIsCheckedBeforeSuccessAndChoiceIsNeverReplayed() = runBlocking {
        val checking = CompletableDeferred<Unit>(); val proof = CompletableDeferred<Boolean>(); val done = CompletableDeferred<Unit>()
        var writes = 0
        val controller = HistoryConflictController(this, { "A" }, { _, _ -> review },
            { _, _, _ -> writes++; throw IOException("reply lost") }, { done.complete(Unit) },
            verify = { _, _, _ -> checking.complete(Unit); proof.await() })
        controller.open("record"); yield(); controller.choose(HistoryConflictChoice.CLOUD)
        checking.await()
        assertTrue(controller.state.value is HistoryConflictState.Checking); assertFalse(done.isCompleted)
        controller.choose(HistoryConflictChoice.DEVICE)
        proof.complete(true); done.await()
        assertEquals(1, writes); assertEquals(HistoryConflictState.Closed, controller.state.value)
        controller.close()
    }
    @Test fun failedOrUnavailableProofRefreshesListWithoutClaimingFailureOrSuccess() = runBlocking {
        for (offline in listOf(false, true)) {
            val refreshed = CompletableDeferred<Unit>(); var done = false
            val controller = HistoryConflictController(this, { "A" }, { _, _ -> review },
                { _, _, _ -> throw IOException("unknown outcome") }, { done = true },
                verify = { _, _, _ -> if (offline) throw IOException("offline"); false },
                onUnconfirmed = { refreshed.complete(Unit) })
            controller.open("record"); yield(); controller.choose(HistoryConflictChoice.DEVICE); refreshed.await()
            val failed = controller.state.value as HistoryConflictState.Failed
            assertTrue(failed.message.contains("doğrulanamadı")); assertFalse(done)
            controller.close()
        }
    }
    @Test fun realTimeoutStartsFreshBoundedVerificationInsteadOfReplayingWrite() = runBlocking {
        val done = CompletableDeferred<Unit>(); var writes = 0; var checks = 0
        val controller = HistoryConflictController(this, { "A" }, { _, _ -> review },
            { _, _, _ -> writes++; awaitCancellation() }, { done.complete(Unit) },
            verify = { _, _, _ -> checks++; true }, resolveTimeoutMillis = 10)
        controller.open("record"); yield(); controller.choose(HistoryConflictChoice.CLOUD)
        withTimeout(2000) { done.await() }
        assertEquals(1, writes); assertEquals(1, checks)
        controller.close()
    }
    @Test fun accountResetRejectsLateNonCooperativeVerification() = runBlocking {
        var owner = "A"; var done = false; var refreshed = false
        val started = CompletableDeferred<Unit>(); val release = CompletableDeferred<Unit>()
        val controller = HistoryConflictController(this, { owner }, { _, _ -> review },
            { _, _, _ -> throw IOException("reply lost") }, { done = true },
            verify = { _, _, _ -> withContext(NonCancellable) { started.complete(Unit); release.await() }; true },
            onUnconfirmed = { refreshed = true })
        controller.open("record"); yield(); controller.choose(HistoryConflictChoice.CLOUD); started.await()
        owner = "B"; controller.close(); release.complete(Unit); yield(); yield()
        assertEquals(HistoryConflictState.Closed, controller.state.value); assertFalse(done); assertFalse(refreshed)
    }
    @Test fun oldVerificationCannotCloseANewReviewInTheSameAccount() = runBlocking {
        val started = CompletableDeferred<Unit>(); val release = CompletableDeferred<Unit>()
        var done = false
        val controller = HistoryConflictController(this, { "A" }, { _, id -> HistoryConflictReview(local.copy(id = id), remote.copy(id = id)) },
            { _, _, _ -> throw IOException("reply lost") }, { done = true },
            verify = { _, _, _ -> withContext(NonCancellable) { started.complete(Unit); release.await() }; true })
        controller.open("record"); yield(); controller.choose(HistoryConflictChoice.CLOUD); started.await()
        controller.close(); controller.open("next"); yield(); release.complete(Unit); yield(); yield()
        assertEquals("next", (controller.state.value as HistoryConflictState.Ready).review.local.id)
        assertFalse(done); controller.close()
    }
}
