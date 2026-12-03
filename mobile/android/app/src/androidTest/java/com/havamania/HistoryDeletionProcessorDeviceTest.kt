package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.*
import org.junit.Test

class HistoryDeletionProcessorDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    @Test fun bulkFailureResumesFromPersistedTargetsAfterDatabaseReopen() = runBlocking {
        val name = "history-background-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
        val first = "00000000-0000-0000-0000-000000000001"
        val second = "00000000-0000-0000-0000-000000000002"
        val remote = linkedSetOf(first, second)
        val calls = mutableListOf<String>()
        try {
            db.weatherDao().insertAiHistory(AiHistoryEntity(id = first, userId = "A"))
            db.weatherDao().insertAiHistory(AiHistoryEntity(id = "other", userId = "B"))
            db.weatherDao().enqueueHistoryDeletion("A", null)
            val interrupted = HistoryDeletionProcessor(db.weatherDao(), { "A" }, listRemote = { remote.toList() },
                deletePlatform = { uid, id -> assertEquals("A", uid); calls.add(id); if (id == second) throw IOException("offline") },
                deleteFirebase = { _, id -> remote.remove(id) })
            assertTrue(runCatching { HistoryOperationLock.mutex.withLock { interrupted.drain("A") } }.isFailure)
            assertEquals(listOf(first, second), calls)
            db.close(); db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
            val resumed = HistoryDeletionProcessor(db.weatherDao(), { "A" }, listRemote = { remote.toList() },
                deletePlatform = { _, id -> calls.add(id) }, deleteFirebase = { _, id -> remote.remove(id) })
            HistoryOperationLock.mutex.withLock { resumed.drain("A") }
            assertEquals(listOf(first, second, second), calls)
            assertTrue(db.weatherDao().getHistoryDeletions("A").isEmpty())
            assertTrue(db.weatherDao().hasHistoryDeletion("A", second))
            assertEquals("other", db.weatherDao().getVisibleAiHistory("B").single().id)
        } finally { db.close(); context.deleteDatabase(name) }
    }
    @Test fun changedAccountAfterPlatformAckDoesNotDeleteFirebaseOrCompleteLocalIntent() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        var owner = "A"
        val id = UUID.randomUUID().toString()
        var firebaseCalled = false
        try {
            db.weatherDao().insertAiHistory(AiHistoryEntity(id = id, userId = "A"))
            db.weatherDao().enqueueHistoryDeletion("A", id)
            val processor = HistoryDeletionProcessor(db.weatherDao(), { owner }, listRemote = { emptyList() },
                deletePlatform = { _, _ -> owner = "B" }, deleteFirebase = { _, _ -> firebaseCalled = true })
            val outcome = runCatching { HistoryOperationLock.mutex.withLock { processor.drain("A") } }
            assertTrue(outcome.exceptionOrNull() is HistoryDeletionSessionChanged)
            assertFalse(firebaseCalled)
            assertEquals(id, db.weatherDao().getHistoryDeletions("A").single().recordId)
            assertNotNull(db.weatherDao().getAiHistoryItem(id, "A"))
        } finally { db.close() }
    }
    @Test fun fullAccountCleanupPreventsAnyOldHistoryCalls() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        var called = false
        try {
            val dao = db.weatherDao()
            dao.enqueueHistoryDeletion("A", UUID.randomUUID().toString())
            dao.deleteAccountData("A")
            val processor = HistoryDeletionProcessor(dao, { "A" }, listRemote = { called = true; emptyList() },
                deletePlatform = { _, _ -> called = true }, deleteFirebase = { _, _ -> called = true })
            assertTrue(runCatching { processor.drain("A") }.exceptionOrNull() is HistoryDeletionSessionChanged)
            assertFalse(called)
        } finally { db.close() }
    }
}
