package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class HistoryDeletionWorkPolicyTest {
    @Test fun pinnedJobDoesNotMatchAnotherAccountOrSignedOutState() {
        val hash = accountOwnerHash("A")
        assertTrue(historyDeletionWorkMatches(hash, "A"))
        assertFalse(historyDeletionWorkMatches(hash, "B"))
        assertFalse(historyDeletionWorkMatches(hash, null))
        assertFalse(historyDeletionWorkMatches(null, "A"))
        assertFalse(historyDeletionWorkMatches(accountOwnerHash("legacy"), "legacy"))
    }
    @Test fun blockedSessionNeverDrainsItsPersistedIntent() = runBlocking {
        var drained = false
        assertEquals(HistoryDeletionWorkDecision.DONE, runHistoryDeletionAttempt({ false }) { drained = true })
        assertFalse(drained)
    }
    @Test fun transientFailureAndTimeoutRequestRetryInsteadOfDroppingWork() = runBlocking {
        assertEquals(HistoryDeletionWorkDecision.RETRY,
            runHistoryDeletionAttempt({ true }) { throw IOException("offline") })
        assertEquals(HistoryDeletionWorkDecision.RETRY,
            runHistoryDeletionAttempt({ true }, 20) { awaitCancellation() })
    }
    @Test fun sessionChangeDuringWorkDoesNotRetryUnderAnotherOwner() = runBlocking {
        var active = true
        assertEquals(HistoryDeletionWorkDecision.DONE, runHistoryDeletionAttempt({ active }) {
            active = false; throw IOException("connection interrupted")
        })
        assertEquals(HistoryDeletionWorkDecision.DONE, runHistoryDeletionAttempt({ true }) {
            throw HistoryDeletionSessionChanged()
        })
    }
    @Test fun externalCancellationIsPropagatedRatherThanConvertedToRetry() = runBlocking {
        var returned = false
        val started = CompletableDeferred<Unit>()
        val job = launch {
            runHistoryDeletionAttempt({ true }) { started.complete(Unit); awaitCancellation() }
            returned = true
        }
        started.await(); job.cancelAndJoin()
        assertFalse(returned)
    }
    @Test fun acknowledgedDrainCompletesWithoutAnotherAttempt() = runBlocking {
        var calls = 0
        assertEquals(HistoryDeletionWorkDecision.DONE, runHistoryDeletionAttempt({ true }) { calls++ })
        assertEquals(1, calls)
    }
}
