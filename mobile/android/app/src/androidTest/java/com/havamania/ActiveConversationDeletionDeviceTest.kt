package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ActiveConversationDeletionDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    @Test fun pendingAndCompletedDeletionInvalidatesOnlyTheOwningConversation() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            dao.insertAiHistory(AiHistoryEntity(id = "saved", userId = "A"))
            assertFalse(dao.observeSavedConversationDeletion("A", "saved").first())
            dao.enqueueHistoryDeletion("A", "saved")
            assertTrue(dao.observeSavedConversationDeletion("A", "saved").first())
            assertFalse(dao.observeSavedConversationDeletion("B", "saved").first())
            assertFalse(dao.observeSavedConversationDeletion("A", "other").first())
            dao.completeHistoryDeletion("A", "saved")
            assertTrue(dao.observeSavedConversationDeletion("A", "saved").first())
        } finally { db.close() }
    }
    @Test fun bulkDeletionDoesNotResetAnUnsavedReplacementInALoop() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            dao.insertAiHistory(AiHistoryEntity(id = "saved", userId = "A"))
            dao.enqueueHistoryDeletion("A", null)
            assertTrue(dao.observeSavedConversationDeletion("A", "saved").first())
            assertFalse(dao.observeSavedConversationDeletion("A", "new-unsaved").first())
            assertFalse(dao.observeSavedConversationDeletion("B", "saved").first())
            dao.completeHistoryDeletion("A", "")
            assertTrue(dao.observeSavedConversationDeletion("A", "saved").first())
            assertFalse(dao.observeSavedConversationDeletion("A", "new-unsaved").first())
        } finally { db.close() }
    }
}
