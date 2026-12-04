package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class HistoryUploadBatchTest {
    @Test fun conflictingRecordRemainsUnacknowledgedButOtherRecordsProceed() = runBlocking {
        val calls = mutableListOf<String>(); val acknowledged = mutableListOf<String>()
        val result = runHistoryUploadBatch(listOf("conflict", "valid")) { id ->
            calls.add(id)
            if (id == "conflict") throw HistoryUploadConflict()
            acknowledged.add(id)
        }
        assertTrue(result is HistoryUploadConflict)
        assertEquals(listOf("conflict", "valid"), calls)
        assertEquals(listOf("valid"), acknowledged)
    }
    @Test fun networkFailureStopsFurtherNetworkCalls() = runBlocking {
        val calls = mutableListOf<String>()
        val result = runCatching { runHistoryUploadBatch(listOf("first", "later")) { id ->
            calls.add(id); throw IOException("offline")
        } }
        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(listOf("first"), calls)
    }
    @Test fun cancellationIsNeverConvertedToAConflict() = runBlocking {
        val started = CompletableDeferred<Unit>(); var reachedNext = false
        val task = launch { runHistoryUploadBatch(listOf(1, 2)) { id ->
            if (id == 1) { started.complete(Unit); awaitCancellation() }
            reachedNext = true
        } }
        started.await(); task.cancelAndJoin()
        assertFalse(reachedNext)
    }
}
