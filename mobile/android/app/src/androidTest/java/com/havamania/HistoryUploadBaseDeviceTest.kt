package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryUploadBaseDeviceTest {
    @Test fun editingPreservesAcknowledgedBaseAcrossRestartAndStaleAckCannotDropNewVersion() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "qa-history-base-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
        val original = AiHistoryEntity(id = "record", userId = "A", timestamp = 1, updatedAt = 100)
        try {
            var dao = db.weatherDao()
            dao.reconcileAiHistory("A", listOf(original), setOf(original.id))
            val first = dao.saveAiHistoryRevision(original.copy(title = "First edit", updatedAt = 200, pendingUpload = true))
            assertEquals(100L, first.syncedUpdatedAt)
            val second = dao.saveAiHistoryRevision(original.copy(title = "Next edit", updatedAt = 300, pendingUpload = true))
            assertEquals(100L, second.syncedUpdatedAt)
            dao.acknowledgeAiHistory(first.id, "A", first.updatedAt)
            db.close()
            db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
            dao = db.weatherDao()
            val pending = dao.getAiHistoryItem("record", "A")!!
            assertTrue(pending.pendingUpload)
            assertEquals(100L, pending.syncedUpdatedAt)
            assertEquals(300L, pending.updatedAt)
            assertNull(dao.getAiHistoryItem("record", "B"))
            assertTrue(runCatching { historyUploadDecision(pending, original.copy(updatedAt = 250)) }
                .exceptionOrNull() is HistoryUploadConflict)
            assertEquals(listOf("record"), dao.getPendingAiHistoryIds("A"))
        } finally { db.close(); check(context.deleteDatabase(name)) }
    }
}
