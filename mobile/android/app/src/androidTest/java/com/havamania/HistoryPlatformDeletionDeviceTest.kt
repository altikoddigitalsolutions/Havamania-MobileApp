package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryPlatformDeletionDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    @Test fun interruptedBulkKeepsRemoteOnlyIdAcrossDatabaseReopenAndIsolatesOwner() = runBlocking {
        val name = "history-platform-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
        try {
            var dao = db.weatherDao()
            dao.insertAiHistory(AiHistoryEntity(id = "local", userId = "A"))
            dao.insertAiHistory(AiHistoryEntity(id = "other", userId = "B"))
            dao.enqueueHistoryDeletion("A", null)
            dao.enqueueHistoryDeletionBatch("A", listOf("remote-only") + dao.getAllAiHistoryIds("A"))
            dao.completeHistoryDeletion("A", "local")
            var firebaseCalled = false
            val failed = runCatching {
                deleteHistoryAcrossServices({ throw IOException("offline") },
                    { firebaseCalled = true }, { dao.completeHistoryDeletion("A", "remote-only") })
            }
            assertTrue(failed.isFailure)
            assertFalse(firebaseCalled)
            db.close()
            db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
            dao = db.weatherDao()
            assertEquals(setOf("", "remote-only"), dao.getHistoryDeletions("A").map { it.recordId }.toSet())
            assertTrue(dao.getHistoryDeletions("B").isEmpty())
            assertTrue(dao.getVisibleAiHistory("A").isEmpty())
            assertEquals("other", dao.getVisibleAiHistory("B").single().id)
            deleteHistoryAcrossServices({}, {}, { dao.completeHistoryDeletion("A", "remote-only") })
            dao.completeHistoryDeletion("A", "")
            assertTrue(dao.getHistoryDeletions("A").isEmpty())
            assertTrue(dao.hasHistoryDeletion("A", "remote-only"))
            assertTrue(dao.hasHistoryDeletion("A", "local"))
            assertEquals("other", dao.getVisibleAiHistory("B").single().id)
        } finally { db.close(); context.deleteDatabase(name) }
    }

    @Test fun firebaseFailureDoesNotAcknowledgeThePlatformIntent() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            dao.insertAiHistory(AiHistoryEntity(id = "record", userId = "A"))
            dao.enqueueHistoryDeletion("A", "record")
            runCatching { deleteHistoryAcrossServices({}, { throw IOException("firebase offline") },
                { dao.completeHistoryDeletion("A", "record") }) }
            assertEquals("record", dao.getHistoryDeletions("A").single().recordId)
            assertNotNull(dao.getAiHistoryItem("record", "A"))
        } finally { db.close() }
    }
}
