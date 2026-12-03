package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class AiHistoryDetailDeletionDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    @Test fun bulkMarkerAlsoHidesARemoteOnlyDetailAndRetainsCompletedTombstone() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            val dao = db.weatherDao()
            dao.enqueueHistoryDeletion("A", null)
            assertTrue(dao.observeHistoryDetailDeletion("A", "remote-only").first())
            assertFalse(dao.observeHistoryDetailDeletion("B", "remote-only").first())
            assertFalse(dao.observeSavedConversationDeletion("A", "new-unsaved").first())
            dao.enqueueHistoryDeletionBatch("A", listOf("remote-only"))
            dao.completeHistoryDeletion("A", "remote-only")
            dao.completeHistoryDeletion("A", "")
            assertTrue(dao.observeHistoryDetailDeletion("A", "remote-only").first())
        } finally { db.close() }
    }
    @Test fun roomInvalidationRemovesAnAlreadyLoadedRemoteDetail() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        val loader = AiHistoryDetailLoader(this, db.weatherDao()::observeHistoryDetailDeletion) { "A" }
        try {
            loader.load("remote-only") { AiHistoryEntity(id = "remote-only", userId = "A") }
            withTimeout(10_000) { loader.state.first { it is AiHistoryDetailState.Ready } }
            db.weatherDao().enqueueHistoryDeletion("A", null)
            withTimeout(10_000) { loader.state.first { it == AiHistoryDetailState.Missing } }
            assertEquals(AiHistoryDetailState.Missing, loader.state.value)
        } finally { loader.reset(); db.close() }
    }
}
