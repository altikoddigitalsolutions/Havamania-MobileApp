package com.havamania

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.*
import org.junit.Test

class HistoryLegacyDeletionMigrationDeviceTest {
    @Test fun oldAcknowledgementsRetryOnlyKnownIdsAndStayCompletedAfterReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "qa-history-v24-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
        val a = UUID.randomUUID().toString().uppercase()
        val b = UUID.randomUUID().toString()
        val pending = UUID.randomUUID().toString()
        val invalid = "00000000-0000-0000-0000-00000000000z"
        val keep = UUID.randomUUID().toString()
        try {
            val dao = db.weatherDao()
            dao.insertAiHistory(AiHistoryEntity(id = keep, userId = "A", title = "Keep"))
            dao.insertHistoryDeletion(HistoryDeletionRequest("A", a, completed = true))
            dao.insertHistoryDeletion(HistoryDeletionRequest("B", b, completed = true))
            dao.insertHistoryDeletion(HistoryDeletionRequest("A", pending))
            for (id in listOf("", "legacy-document", invalid))
                dao.insertHistoryDeletion(HistoryDeletionRequest("A", id, completed = true))
            dao.insertHistoryDeletion(HistoryDeletionRequest("legacy", UUID.randomUUID().toString(), completed = true))
            db.close()
            // Version 24 has the same table layout; seed its actual persisted completion state.
            SQLiteDatabase.openDatabase(context.getDatabasePath(name).path, null, SQLiteDatabase.OPEN_READWRITE)
                .use { it.version = 24 }
            db = Room.databaseBuilder(context, WeatherDatabase::class.java, name)
                .addMigrations(WeatherDatabase.MIGRATION_24_25).build()
            assertEquals(setOf(a, pending), db.weatherDao().getHistoryDeletions("A").map { it.recordId }.toSet())
            assertEquals(listOf(b), db.weatherDao().getHistoryDeletions("B").map { it.recordId })
            assertTrue(db.weatherDao().getHistoryDeletions("legacy").isEmpty())
            assertTrue(db.weatherDao().hasHistoryDeletion("A", invalid))
            var shouldFail = true
            val platform = mutableListOf<String>()
            val firebase = mutableListOf<String>()
            fun processor() = HistoryDeletionProcessor(db.weatherDao(), { "A" }, listRemote = {
                fail("Individual backfill must not enumerate or bulk-delete other history"); emptyList()
            }, deletePlatform = { owner, id ->
                assertEquals("A", owner)
                platform.add(id)
                if (shouldFail) throw IOException("offline")
            }, deleteFirebase = { owner, id -> assertEquals("A", owner); firebase.add(id) })
            assertTrue(runCatching { HistoryOperationLock.mutex.withLock { processor().drain("A") } }.isFailure)
            assertTrue(firebase.isEmpty())
            db.close()
            db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
            assertEquals(2, db.weatherDao().getHistoryDeletions("A").size)
            shouldFail = false
            HistoryOperationLock.mutex.withLock { processor().drain("A") }
            assertEquals(setOf(a, pending), firebase.toSet())
            assertTrue(platform.all { it == a || it == pending })
            assertTrue(db.weatherDao().getHistoryDeletions("A").isEmpty())
            assertEquals(listOf(b), db.weatherDao().getHistoryDeletions("B").map { it.recordId })
            // Remove only the synthetic legacy bulk marker to isolate the individual tombstone check.
            db.weatherDao().removeHistoryDeletion("A", "")
            db.weatherDao().mergeAiHistory(AiHistoryEntity(id = a, userId = "A"))
            assertNull(db.weatherDao().getAiHistoryItem(a, "A"))
            assertEquals("Keep", db.weatherDao().getAiHistoryItem(keep, "A")!!.title)
            db.close()
            db = Room.databaseBuilder(context, WeatherDatabase::class.java, name).build()
            assertTrue(db.weatherDao().getHistoryDeletions("A").isEmpty())
            assertTrue(db.weatherDao().hasHistoryDeletion("A", a))
        } finally { db.close(); check(context.deleteDatabase(name)) }
    }
}
