package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryRemoteDeletionFenceDeviceTest {
    @Test fun confirmedRemoteDeletionRejectsStaleSnapshotAfterReopenWithoutQueuingRemoteMutation() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "qa-remote-history-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
        val removed = AiHistoryEntity(id = UUID.randomUUID().toString(), userId = "A", updatedAt = 100)
        val kept = removed.copy(id = UUID.randomUUID().toString())
        val foreign = removed.copy(id = UUID.randomUUID().toString(), userId = "B")
        try {
            db.weatherDao().reconcileAiHistory("A", listOf(removed, kept), setOf(removed.id, kept.id))
            db.weatherDao().reconcileAiHistory("B", listOf(foreign), setOf(foreign.id))
            db.weatherDao().reconcileAiHistory("A", listOf(kept), setOf(kept.id))
            assertTrue(db.weatherDao().hasHistoryDeletion("A", removed.id))
            assertFalse(db.weatherDao().hasHistoryDeletion("B", removed.id))
            assertTrue(db.weatherDao().getHistoryDeletions("A").isEmpty())
            db.close()
            db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
            db.weatherDao().reconcileAiHistory("A", listOf(removed, kept), setOf(removed.id, kept.id))
            assertNull(db.weatherDao().getAiHistoryItem(removed.id, "A"))
            assertEquals(listOf(kept.id), db.weatherDao().getVisibleAiHistory("A").map { it.id })
            assertNotNull(db.weatherDao().getAiHistoryItem(foreign.id, "B"))
            assertTrue(db.weatherDao().getHistoryDeletions("A").isEmpty())
        } finally { db.close(); check(context.deleteDatabase(name)) }
    }

    @Test fun missingServerDocumentCannotFencePendingEditsUnknownRowsOrPresentRawIds() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            val edited = AiHistoryEntity(id = "edited", userId = "A", updatedAt = 100)
            val raw = edited.copy(id = "raw")
            dao.reconcileAiHistory("A", listOf(edited, raw), setOf(edited.id, raw.id))
            dao.saveAiHistoryRevision(edited.copy(updatedAt = 200, pendingUpload = true))
            dao.insertAiHistory(edited.copy(id = "unknown"))
            dao.reconcileAiHistory("A", emptyList(), setOf(raw.id))
            for (id in listOf("edited", "unknown", "raw")) {
                assertNotNull(dao.getAiHistoryItem(id, "A"))
                assertFalse(dao.hasHistoryDeletion("A", id))
            }
            assertEquals(listOf("edited"), dao.getPendingAiHistoryIds("A"))
        } finally { db.close() }
    }
    @Test fun snapshotCrossingUploadAckCannotDeleteTheNewlyAcknowledgedRow() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            val fence = HistorySnapshotWriteFence()
            val stale = fence.capture()
            val item = AiHistoryEntity(id = "new-upload", userId = "A", updatedAt = 100, pendingUpload = true)
            fence.write {
                dao.insertAiHistory(item)
                dao.acknowledgeAiHistory(item.id, item.userId, item.updatedAt)
            }
            dao.reconcileAiHistory("A", emptyList(), emptySet(), allowAbsence = fence.accepts(stale))
            assertNotNull(dao.getAiHistoryItem(item.id, "A"))
            assertFalse(dao.hasHistoryDeletion("A", item.id))
            val fresh = fence.capture()
            dao.reconcileAiHistory("A", emptyList(), emptySet(), allowAbsence = fence.accepts(fresh))
            assertNull(dao.getAiHistoryItem(item.id, "A"))
            assertTrue(dao.hasHistoryDeletion("A", item.id))
        } finally { db.close() }
    }

    @Test fun remoteAbsenceCannotDiscardTargetsOfAnExistingBulkDeletion() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            val item = AiHistoryEntity(id = UUID.randomUUID().toString(), userId = "A", updatedAt = 100)
            dao.reconcileAiHistory("A", listOf(item), setOf(item.id))
            dao.enqueueHistoryDeletion("A", null)
            dao.reconcileAiHistory("A", emptyList(), emptySet())
            assertNotNull(dao.getAiHistoryItem(item.id, "A"))
            assertEquals(listOf(""), dao.getHistoryDeletions("A").map { it.recordId })
            val platform = mutableListOf<String>()
            val processor = HistoryDeletionProcessor(dao, { "A" }, listRemote = { emptyList() },
                deletePlatform = { _, id -> platform.add(id) }, deleteFirebase = { _, _ -> })
            processor.drain("A")
            assertEquals(listOf(item.id), platform)
            assertTrue(dao.getHistoryDeletions("A").isEmpty())
        } finally { db.close() }
    }

}
