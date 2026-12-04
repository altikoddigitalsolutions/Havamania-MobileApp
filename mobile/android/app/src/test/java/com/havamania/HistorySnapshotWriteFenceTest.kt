package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class HistorySnapshotWriteFenceTest {
    @Test fun oldAndInFlightSnapshotsCannotEstablishAbsenceAfterUpload() = runBlocking {
        val fence = HistorySnapshotWriteFence()
        val before = fence.capture()
        assertTrue(fence.accepts(before))
        var during: HistorySnapshotWriteFence.Stamp? = null
        fence.write {
            assertFalse(fence.accepts(before))
            during = fence.capture()
            assertFalse(fence.accepts(during!!))
        }
        assertFalse(fence.accepts(before))
        assertFalse(fence.accepts(during!!))
        assertTrue(fence.accepts(fence.capture()))
    }
    @Test fun overlappingWritersRemainBlockedUntilBothFinish() = runBlocking {
        val fence = HistorySnapshotWriteFence()
        val firstStarted = CompletableDeferred<Unit>(); val releaseFirst = CompletableDeferred<Unit>()
        val first = launch { fence.write { firstStarted.complete(Unit); releaseFirst.await() } }
        firstStarted.await()
        fence.write { assertFalse(fence.accepts(fence.capture())) }
        assertFalse(fence.accepts(fence.capture()))
        releaseFirst.complete(Unit); first.join()
        assertTrue(fence.accepts(fence.capture()))
    }
    @Test fun cancellationAndFailureReleaseTheFenceAndInvalidateOldSnapshots() = runBlocking {
        val fence = HistorySnapshotWriteFence()
        val before = fence.capture()
        val started = CompletableDeferred<Unit>()
        val job = launch { fence.write { started.complete(Unit); awaitCancellation() } }
        started.await(); job.cancelAndJoin()
        assertFalse(fence.accepts(before))
        assertTrue(fence.accepts(fence.capture()))
        runCatching { fence.write { error("offline") } }
        assertTrue(fence.accepts(fence.capture()))
    }
}
