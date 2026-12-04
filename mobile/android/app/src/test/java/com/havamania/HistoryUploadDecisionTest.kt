package com.havamania

import org.junit.Assert.*
import org.junit.Test

class HistoryUploadDecisionTest {
    private val base = AiHistoryEntity(id = "conversation", userId = "A", title = "Original", timestamp = 1, updatedAt = 100)
    private val edit = base.copy(title = "Edited", updatedAt = 200, syncedUpdatedAt = 100, pendingUpload = true)
    private fun conflict(local: AiHistoryEntity, remote: AiHistoryEntity?) {
        assertTrue(runCatching { historyUploadDecision(local, remote) }.exceptionOrNull() is HistoryUploadConflict)
    }
    @Test fun newRecordMayBeCreatedButKnownDeletedRecordCannotBeRecreated() {
        assertEquals(HistoryUploadDecision.WRITE, historyUploadDecision(base, null))
        conflict(edit, null)
    }
    @Test fun onlyUnchangedBaseAllowsAnEdit() {
        assertEquals(HistoryUploadDecision.WRITE, historyUploadDecision(edit, base))
        conflict(edit, base.copy(title = "Other device", updatedAt = 150))
        conflict(edit.copy(updatedAt = 999999), base.copy(updatedAt = 150))
    }
    @Test fun lostAcknowledgementIsIdempotentAndLocalFlagsAreNotContent() {
        assertEquals(HistoryUploadDecision.ACKNOWLEDGED,
            historyUploadDecision(edit, edit.copy(pendingUpload = false, syncedUpdatedAt = null)))
    }
    @Test fun equalVersionDifferentContentAndUnknownBaseCannotOverwriteRemote() {
        conflict(edit, edit.copy(title = "Other device"))
        conflict(edit.copy(syncedUpdatedAt = null), base)
    }
    @Test fun foreignIdentityIsRejectedEvenWithMatchingVersion() {
        conflict(edit, base.copy(userId = "B"))
        conflict(edit, base.copy(id = "other"))
    }
}
