package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryConflictResolutionDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val local = AiHistoryEntity(id = "review", userId = "A", title = "Local", timestamp = 1,
        updatedAt = 200, pendingUpload = true, syncedUpdatedAt = 100)
    private val remote = local.copy(title = "Cloud", updatedAt = 150, pendingUpload = false, syncedUpdatedAt = null)
    @Test fun choosingCloudReplacesOnlyTheReviewedPendingCopy() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            dao.insertAiHistory(local)
            dao.insertAiHistory(local.copy(id = "other", userId = "B"))
            dao.resolveReviewedHistory(local, remote, false)
            val saved = dao.getAiHistoryItem(local.id, "A")!!
            assertEquals("Cloud", saved.title); assertFalse(saved.pendingUpload)
            assertEquals(150L, saved.syncedUpdatedAt)
            assertEquals("Local", dao.getAiHistoryItem("other", "B")!!.title)
        } finally { db.close() }
    }
    @Test fun choosingDeviceCreatesDurableFreshVersionAndKeepsPendingUntilAck() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao(); dao.insertAiHistory(local)
            val prepared = dao.resolveReviewedHistory(local, remote, true)
            assertEquals(201L, prepared.updatedAt); assertEquals(150L, prepared.syncedUpdatedAt)
            assertTrue(prepared.pendingUpload); assertEquals("Local", prepared.title)
            assertEquals(listOf(local.id), dao.getPendingAiHistoryIds("A"))
            assertEquals(HistoryUploadDecision.WRITE, historyUploadDecision(prepared, remote))
        } finally { db.close() }
    }
    @Test fun newerLocalEditDeletionAndForeignOwnerCannotBeOverwrittenByOldReview() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao(); dao.insertAiHistory(local)
            val edited = dao.saveAiHistoryRevision(local.copy(updatedAt = 300, title = "New edit"))
            assertTrue(runCatching { dao.resolveReviewedHistory(local, remote, false) }.exceptionOrNull() is HistoryReviewChanged)
            assertEquals("New edit", dao.getAiHistoryItem(local.id, "A")!!.title)
            assertTrue(runCatching { dao.resolveReviewedHistory(edited, remote.copy(userId = "B"), true) }
                .exceptionOrNull() is HistoryReviewChanged)
            dao.enqueueHistoryDeletion("A", local.id)
            assertTrue(runCatching { dao.resolveReviewedHistory(edited, remote, false) }.exceptionOrNull() is HistoryReviewChanged)
        } finally { db.close() }
    }
}
