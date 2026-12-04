package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryConflictVerificationDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val local = AiHistoryEntity(id = "record", userId = "A", title = "Local", timestamp = 1,
        updatedAt = 200, syncedUpdatedAt = 100, pendingUpload = true)
    private val remote = local.copy(title = "Cloud", updatedAt = 150, syncedUpdatedAt = null, pendingUpload = false)
    private val review = HistoryConflictReview(local, remote)
    @Test fun committedCloudChoiceIsProvenFromRoomWithoutRemoteWriteOrRead() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao(); dao.insertAiHistory(local); dao.resolveReviewedHistory(local, remote, false)
            assertTrue(verifyHistoryResolution(review, HistoryConflictChoice.CLOUD,
                { dao.getAiHistoryItem(local.id, "A") }, { fail("No network"); null }, { fail("No replay") }, {}))
        } finally { db.close() }
    }
    @Test fun preparedChoiceSurvivesReopenAndMatchingRemoteRecoversOnlyMetadataAck() = runBlocking {
        val name = "qa-conflict-ack-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
        try {
            db.weatherDao().insertAiHistory(local)
            db.weatherDao().insertAiHistory(local.copy(id = "other", userId = "B"))
            val prepared = db.weatherDao().resolveReviewedHistory(local, remote, true)
            db.close(); db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
            val dao = db.weatherDao()
            assertTrue(verifyHistoryResolution(review, HistoryConflictChoice.DEVICE,
                { dao.getAiHistoryItem(local.id, "A") }, { prepared.copy(pendingUpload = false, syncedUpdatedAt = null) },
                { assertTrue(dao.confirmReviewedHistoryUpload(it)) }, {}))
            assertEquals("Local", dao.getAiHistoryItem(local.id, "A")!!.title)
            assertFalse(dao.getAiHistoryItem(local.id, "A")!!.pendingUpload)
            assertEquals(prepared.updatedAt, dao.getAiHistoryItem(local.id, "A")!!.syncedUpdatedAt)
            assertTrue(dao.getAiHistoryItem("other", "B")!!.pendingUpload)
        } finally { db.close(); check(context.deleteDatabase(name)) }
    }
    @Test fun newEditDuringProbeCannotBeAcknowledgedByAnOlderReply() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao(); dao.insertAiHistory(local)
            val prepared = dao.resolveReviewedHistory(local, remote, true)
            var ack = false
            assertFalse(verifyHistoryResolution(review, HistoryConflictChoice.DEVICE,
                { dao.getAiHistoryItem(local.id, "A") }, {
                    dao.saveAiHistoryRevision(prepared.copy(updatedAt = 300, title = "Later edit")); prepared
                }, { ack = dao.confirmReviewedHistoryUpload(it) }, {}))
            assertFalse(ack); assertEquals("Later edit", dao.getAiHistoryItem(local.id, "A")!!.title)
            assertTrue(dao.getAiHistoryItem(local.id, "A")!!.pendingUpload)
        } finally { db.close() }
    }
    @Test fun deletionAndFullAccountCleanupFenceLateAcknowledgements() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao(); dao.insertAiHistory(local)
            val prepared = dao.resolveReviewedHistory(local, remote, true)
            dao.enqueueHistoryDeletion("A", local.id)
            assertFalse(dao.confirmReviewedHistoryUpload(prepared))
            assertTrue(dao.getAiHistoryItem(local.id, "A")!!.pendingUpload.not())
            dao.deleteAccountData("A")
            assertFalse(dao.confirmReviewedHistoryUpload(prepared))
            assertNull(dao.getAiHistoryItem(local.id, "A"))
        } finally { db.close() }
    }
}
