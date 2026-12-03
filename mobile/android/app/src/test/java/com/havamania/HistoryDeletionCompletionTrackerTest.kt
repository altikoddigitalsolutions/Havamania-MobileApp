package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class HistoryDeletionCompletionTrackerTest {
    @Test fun emptyQueueIsNotSuccessWhenIntentWasNeverPersisted() = runBlocking {
        val tracker = HistoryDeletionCompletionTracker { "A" }
        tracker.begin("A", "record")
        var queried = false
        assertFalse(tracker.reconcile("A", { queried = true; false }, { true }, { fail("Registration failed") }))
        assertFalse(queried)
    }
    @Test fun persistedPendingIntentKeepsErrorAndAcknowledgementClearsOnlyOnce() = runBlocking {
        val tracker = HistoryDeletionCompletionTracker { "A" }
        val ticket = tracker.begin("A", "record")
        tracker.accept(ticket)
        var cleared = 0
        assertFalse(tracker.reconcile("A", { true }, { true }, { cleared++ }))
        assertTrue(tracker.reconcile("A", { assertEquals("record", it); false }, { true }, { cleared++ }))
        assertFalse(tracker.reconcile("A", { false }, { true }, { cleared++ }))
        assertEquals(1, cleared)
    }
    @Test fun staleDatabaseCheckCannotClearAReplacementIntentEvenForSameRecord() = runBlocking {
        val tracker = HistoryDeletionCompletionTracker { "A" }
        tracker.begin("A", "same", true)
        val gate = CompletableDeferred<Boolean>()
        var cleared = false
        val check = launch { tracker.reconcile("A", { gate.await() }, { true }, { cleared = true }) }
        yield()
        tracker.begin("A", "same", true)
        gate.complete(false); check.join()
        assertFalse(cleared)
        assertTrue(tracker.reconcile("A", { false }, { true }, {}))
    }
    @Test fun accountChangeDuringReadNeverClearsTheNewOwnersError() = runBlocking {
        var owner = "A"
        val tracker = HistoryDeletionCompletionTracker { owner }
        tracker.begin("A", "record", true)
        var cleared = false
        assertFalse(tracker.reconcile("A", { owner = "B"; false }, { true }, { cleared = true }))
        assertFalse(cleared)
    }
    @Test fun runningForegroundOperationPreventsOldCompletionFromPublishing() = runBlocking {
        var busy = false
        val tracker = HistoryDeletionCompletionTracker { "A" }
        tracker.begin("A", "record", true)
        assertFalse(tracker.reconcile("A", { busy = true; false }, { !busy }, { fail("Foreground operation replaced state") }))
        busy = false
        assertTrue(tracker.reconcile("A", { false }, { !busy }, {}))
    }
    @Test fun cancelledReadCannotPublishAndBulkSentinelIsTracked() = runBlocking {
        val tracker = HistoryDeletionCompletionTracker { "A" }
        tracker.begin("A", "", true)
        val gate = CompletableDeferred<Boolean>()
        var cleared = false
        val job = launch { tracker.reconcile("A", { withContext(NonCancellable) { gate.await() } }, { true }, { cleared = true }) }
        yield(); job.cancel(); gate.complete(false); job.join()
        assertFalse(cleared)
        assertTrue(tracker.reconcile("A", { assertEquals("", it); false }, { true }, {}))
    }
    @Test fun resetRejectsACompletionAlreadyInFlight() = runBlocking {
        val tracker = HistoryDeletionCompletionTracker { "A" }
        tracker.begin("A", "record", true)
        assertFalse(tracker.reconcile("A", { tracker.reset(); false }, { true }, { fail("Reset intent must not publish") }))
    }
}
