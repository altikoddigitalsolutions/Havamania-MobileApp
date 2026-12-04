package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class HistoryConflictControllerTest {
    private val local = AiHistoryEntity(id = "record", userId = "A", updatedAt = 200, pendingUpload = true)
    private val remote = local.copy(updatedAt = 150, pendingUpload = false)
    @Test fun openingAndClosingNeverResolveOrDiscardEitherVersion() = runBlocking {
        var writes = 0
        val controller = HistoryConflictController(this, { "A" }, { _, _ -> HistoryConflictReview(local, remote) },
            { _, _, _ -> writes++ }, {})
        controller.open("record"); yield()
        assertTrue(controller.state.value is HistoryConflictState.Ready)
        controller.close()
        assertEquals(0, writes)
        assertEquals(HistoryConflictState.Closed, controller.state.value)
    }
    @Test fun explicitChoiceIsBoundToReviewAndDoubleTapCannotWriteTwice() = runBlocking {
        val ack = CompletableDeferred<Unit>(); var writes = 0; var done = 0
        val controller = HistoryConflictController(this, { "A" }, { _, _ -> HistoryConflictReview(local, remote) },
            { uid, review, choice ->
                assertEquals("A", uid); assertEquals(local, review.local)
                assertEquals(HistoryConflictChoice.CLOUD, choice); writes++; ack.await()
            }, { done++ })
        controller.open("record"); yield()
        controller.choose(HistoryConflictChoice.CLOUD); controller.choose(HistoryConflictChoice.DEVICE); yield()
        assertEquals(1, writes); assertEquals(0, done)
        assertTrue(controller.state.value is HistoryConflictState.Applying)
        ack.complete(Unit); yield()
        assertEquals(1, done); assertEquals(HistoryConflictState.Closed, controller.state.value)
    }
    @Test fun changedServerRequiresFreshReviewBeforeAnotherChoice() = runBlocking {
        var writes = 0
        val controller = HistoryConflictController(this, { "A" }, { _, _ -> HistoryConflictReview(local, remote) },
            { _, _, _ -> writes++; throw HistoryReviewChanged() }, {})
        controller.open("record"); yield(); controller.choose(HistoryConflictChoice.DEVICE); yield()
        assertTrue(controller.state.value is HistoryConflictState.Failed)
        controller.choose(HistoryConflictChoice.DEVICE); yield()
        assertEquals(1, writes)
        controller.close()
    }
    @Test fun missingRemoteNeverEnablesAutomaticRecreation() = runBlocking {
        var writes = 0
        val controller = HistoryConflictController(this, { "A" }, { _, _ -> HistoryConflictReview(local, null) },
            { _, _, _ -> writes++ }, {})
        controller.open("record"); yield(); controller.choose(HistoryConflictChoice.DEVICE); yield()
        assertEquals(0, writes); assertTrue(controller.state.value is HistoryConflictState.Ready)
        controller.close()
    }
    @Test fun accountResetRejectsNonCooperativeLateRead() = runBlocking {
        var uid = "A"; var done = 0
        val read = CompletableDeferred<Unit>()
        val controller = HistoryConflictController(this, { uid }, { _, _ ->
            withContext(NonCancellable) { read.await() }; HistoryConflictReview(local, remote)
        }, { _, _, _ -> }, { done++ })
        controller.open("record"); yield()
        uid = "B"; controller.close(); read.complete(Unit); yield(); yield()
        assertEquals(HistoryConflictState.Closed, controller.state.value); assertEquals(0, done)
    }
    @Test fun accountResetRejectsNonCooperativeLateResolutionAcknowledgement() = runBlocking {
        var uid = "A"; var done = 0
        val ack = CompletableDeferred<Unit>()
        val controller = HistoryConflictController(this, { uid }, { _, _ -> HistoryConflictReview(local, remote) },
            { _, _, _ -> withContext(NonCancellable) { ack.await() } }, { done++ })
        controller.open("record"); yield(); controller.choose(HistoryConflictChoice.CLOUD); yield()
        assertTrue(controller.state.value is HistoryConflictState.Applying)
        uid = "B"; controller.close(); ack.complete(Unit); yield(); yield()
        assertEquals(HistoryConflictState.Closed, controller.state.value); assertEquals(0, done)
    }
    @Test fun foreignReviewIsNeverPublishedAsComparableContent() = runBlocking {
        val controller = HistoryConflictController(this, { "A" }, { _, _ ->
            HistoryConflictReview(local, remote.copy(userId = "B"))
        }, { _, _, _ -> fail("No foreign resolution") }, {})
        controller.open("record"); yield()
        assertTrue(controller.state.value is HistoryConflictState.Failed)
        controller.close()
    }

}
