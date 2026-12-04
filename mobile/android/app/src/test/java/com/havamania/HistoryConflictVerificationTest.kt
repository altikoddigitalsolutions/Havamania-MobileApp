package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class HistoryConflictVerificationTest {
    private val local = AiHistoryEntity(id = "record", userId = "A", title = "Local", timestamp = 1,
        updatedAt = 200, syncedUpdatedAt = 100, pendingUpload = true)
    private val remote = local.copy(title = "Cloud", updatedAt = 150, syncedUpdatedAt = null, pendingUpload = false)
    private val review = HistoryConflictReview(local, remote)
    @Test fun cloudSelectionAlreadyCommittedNeedsNoNetworkOrReplay() = runBlocking {
        val committed = reviewedHistorySelection(local, remote, false)
        assertTrue(verifyHistoryResolution(review, HistoryConflictChoice.CLOUD, { committed },
            { fail("No network required"); null }, { fail("No acknowledgement write") }, {}))
    }
    @Test fun matchingServerRecoversOnlyTheExactPreparedLocalAcknowledgement() = runBlocking {
        var current = reviewedHistorySelection(local, remote, true)
        val server = current.copy(pendingUpload = false, syncedUpdatedAt = null)
        var acknowledgements = 0
        assertTrue(verifyHistoryResolution(review, HistoryConflictChoice.DEVICE, { current }, { server }, {
            assertEquals(current, it); acknowledgements++
            current = it.copy(pendingUpload = false, syncedUpdatedAt = it.updatedAt)
        }, {}))
        assertEquals(1, acknowledgements)
    }
    @Test fun differentServerContentCannotAcknowledgePendingSelection() = runBlocking {
        val current = reviewedHistorySelection(local, remote, true)
        var acknowledged = false
        assertFalse(verifyHistoryResolution(review, HistoryConflictChoice.DEVICE, { current },
            { current.copy(title = "Changed") }, { acknowledged = true }, {}))
        assertFalse(acknowledged)
    }
    @Test fun newerLocalEditDuringServerReadIsNeverAcknowledged() = runBlocking {
        var current = reviewedHistorySelection(local, remote, true)
        val server = current
        var acknowledged = false
        assertFalse(verifyHistoryResolution(review, HistoryConflictChoice.DEVICE, { current }, {
            current = current.copy(updatedAt = current.updatedAt + 1, title = "New edit"); server
        }, { acknowledged = true }, {}))
        assertFalse(acknowledged)
    }
    @Test fun missingOrForeignLocalRowCannotTriggerRemoteReadOrAck() = runBlocking {
        for (row in listOf(null, local.copy(userId = "B"))) {
            assertFalse(verifyHistoryResolution(review, HistoryConflictChoice.DEVICE, { row },
                { fail("No foreign read"); null }, { fail("No foreign ack") }, {}))
        }
    }
    @Test fun sessionChangeAfterServerReadStopsTheAcknowledgement() = runBlocking {
        var owner = "A"; var acknowledged = false
        val current = reviewedHistorySelection(local, remote, true)
        val result = runCatching { verifyHistoryResolution(review, HistoryConflictChoice.DEVICE, { current }, {
            owner = "B"; current
        }, { acknowledged = true }, { if (owner != "A") throw CancellationException("Owner changed") }) }
        assertTrue(result.exceptionOrNull() is CancellationException); assertFalse(acknowledged)
    }
    @Test fun uncommittedCloudChoiceAndIncorrectLocalReceiptAreNotSuccess() = runBlocking {
        assertFalse(verifyHistoryResolution(review, HistoryConflictChoice.CLOUD, { local },
            { fail("No replay"); null }, { fail("No write") }, {}))
        val wrongReceipt = reviewedHistorySelection(local, remote, true).copy(pendingUpload = false, syncedUpdatedAt = 100)
        assertFalse(verifyHistoryResolution(review, HistoryConflictChoice.DEVICE, { wrongReceipt },
            { fail("Unrelated receipt must not query"); null }, { fail("No write") }, {}))
    }
}
