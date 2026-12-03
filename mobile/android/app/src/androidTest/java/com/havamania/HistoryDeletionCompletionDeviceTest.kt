package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryDeletionCompletionDeviceTest {
    @Test fun backgroundAcknowledgementClearsOnlyThePersistedUiIntent() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            val tracker = HistoryDeletionCompletionTracker { "A" }
            val ticket = tracker.begin("A", "record")
            var error: String? = "Silme tamamlanamadı"
            assertFalse(tracker.reconcile("A", { false }, { true }, { error = null }))
            assertNotNull(error)
            dao.enqueueHistoryDeletion("A", "record"); tracker.accept(ticket)
            assertEquals(listOf("record"), dao.observePendingHistoryDeletionIds("A").first())
            assertTrue(dao.observePendingHistoryDeletionIds("B").first().isEmpty())
            assertFalse(tracker.reconcile("A", { id -> dao.getHistoryDeletions("A").any { it.recordId == id } }, { true }, { error = null }))
            dao.completeHistoryDeletion("A", "record")
            assertTrue(dao.observePendingHistoryDeletionIds("A").first().isEmpty())
            assertTrue(tracker.reconcile("A", { id -> dao.getHistoryDeletions("A").any { it.recordId == id } }, { true }, { error = null }))
            assertNull(error)
        } finally { db.close() }
    }

    @Test fun deletionRecoveryWaitsForTheWholeQueueAndDoesNotDropPendingUploads() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            dao.insertAiHistory(AiHistoryEntity(id = "unsent", userId = "A", pendingUpload = true))
            dao.enqueueHistoryDeletion("A", "one")
            dao.enqueueHistoryDeletion("A", "two")
            val tracker = HistoryDeletionCompletionTracker { "A" }
            tracker.begin("A", "", accepted = true)
            var error: String? = "Bekleyen kayıt veya silme tamamlanamadı"
            dao.completeHistoryDeletion("A", "one")
            assertFalse(tracker.reconcile("A", { dao.getHistoryDeletions("A").isNotEmpty() }, { true }, { error = null }))
            assertNotNull(error)
            dao.completeHistoryDeletion("A", "two")
            assertTrue(tracker.reconcile("A", { dao.getHistoryDeletions("A").isNotEmpty() }, { true }, { error = null }))
            assertNull(error)
            assertEquals(listOf("unsent"), dao.getPendingAiHistoryIds("A"))
        } finally { db.close() }
    }
}
