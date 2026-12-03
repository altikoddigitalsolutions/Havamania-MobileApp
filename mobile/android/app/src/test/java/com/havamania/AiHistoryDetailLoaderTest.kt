package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class AiHistoryDetailLoaderTest {
    @Test fun deletionBeforeOrDuringReadHidesHistoryDetail() = runBlocking {
        var deleted = true
        val record = AiHistoryEntity(id = "record", userId = "A")
        assertNull(readVisibleHistoryDetail({ deleted }) {
            fail("A deleted conversation must not be fetched")
            record
        })
        deleted = false
        assertEquals(record, readVisibleHistoryDetail({ deleted }) { record })
        assertNull(readVisibleHistoryDetail({ deleted }) {
            deleted = true
            record
        })
    }

    @Test fun emptyInitialListDoesNotMeanMissingWhileReadIsPending() = runBlocking {
        val result = CompletableDeferred<AiHistoryEntity?>()
        val loader = AiHistoryDetailLoader(this) { "A" }
        loader.load { result.await() }
        yield()
        assertEquals(AiHistoryDetailState.Loading, loader.state.value)
        result.complete(AiHistoryEntity(id = "record", userId = "A"))
        yield()
        assertEquals("record", (loader.state.value as AiHistoryDetailState.Ready).item.id)
    }

    @Test fun confirmedAbsenceShowsMissing() = runBlocking {
        val loader = AiHistoryDetailLoader(this) { "A" }
        loader.load { null }
        yield()
        assertEquals(AiHistoryDetailState.Missing, loader.state.value)
    }

    @Test fun failedReadShowsErrorAndRetryCanRecover() = runBlocking {
        val loader = AiHistoryDetailLoader(this) { "A" }
        loader.load { error("offline") }
        yield()
        assertEquals(AiHistoryDetailState.Failed, loader.state.value)
        loader.load { AiHistoryEntity(id = "cached") }
        yield()
        assertTrue(loader.state.value is AiHistoryDetailState.Ready)
    }

    @Test fun oldDetailCannotReplaceNewNavigationEvenWhenCancellationIsIgnored() = runBlocking {
        val old = CompletableDeferred<AiHistoryEntity?>()
        val loader = AiHistoryDetailLoader(this) { "A" }
        loader.load { withContext(NonCancellable) { old.await() } }
        yield()
        loader.load { AiHistoryEntity(id = "new") }
        yield()
        old.complete(AiHistoryEntity(id = "old"))
        yield(); yield()
        assertEquals("new", (loader.state.value as AiHistoryDetailState.Ready).item.id)
    }

    @Test fun accountChangeDoesNotPublishPreviousOwnersRecord() = runBlocking {
        var uid = "A"
        val result = CompletableDeferred<AiHistoryEntity?>()
        val loader = AiHistoryDetailLoader(this) { uid }
        loader.load { result.await() }
        yield()
        uid = "B"
        loader.reset()
        result.complete(AiHistoryEntity(id = "private", userId = "A"))
        yield()
        assertEquals(AiHistoryDetailState.Loading, loader.state.value)
    }

    @Test fun deletionAfterReadyRemovesTheCachedDetail() = runBlocking {
        val removed = kotlinx.coroutines.flow.MutableStateFlow(false)
        val loader = AiHistoryDetailLoader(this, { _, _ -> removed }) { "A" }
        try {
            loader.load("record") { AiHistoryEntity(id = "record", userId = "A") }; yield()
            assertTrue(loader.state.value is AiHistoryDetailState.Ready)
            removed.value = true; yield()
            assertEquals(AiHistoryDetailState.Missing, loader.state.value)
        } finally { loader.reset() }
    }
    @Test fun deletionCancelsReadAndRejectsItsLateNonCooperativeResult() = runBlocking {
        val removed = kotlinx.coroutines.flow.MutableStateFlow(false)
        val result = CompletableDeferred<AiHistoryEntity?>()
        val loader = AiHistoryDetailLoader(this, { _, _ -> removed }) { "A" }
        try {
            loader.load("record") { withContext(NonCancellable) { result.await() } }; yield()
            removed.value = true; yield()
            assertEquals(AiHistoryDetailState.Missing, loader.state.value)
            result.complete(AiHistoryEntity(id = "record", userId = "A")); yield(); yield()
            assertEquals(AiHistoryDetailState.Missing, loader.state.value)
        } finally { result.complete(null); loader.reset() }
    }
    @Test fun oldDeletionCannotReplaceTheNewDetail() = runBlocking {
        val old = kotlinx.coroutines.flow.MutableStateFlow(false)
        val next = kotlinx.coroutines.flow.MutableStateFlow(false)
        val loader = AiHistoryDetailLoader(this, { _, id -> if (id == "old") old else next }) { "A" }
        try {
            loader.load("old") { AiHistoryEntity(id = "old", userId = "A") }; yield()
            loader.load("new") { AiHistoryEntity(id = "new", userId = "A") }; yield()
            old.value = true; yield()
            assertEquals("new", (loader.state.value as AiHistoryDetailState.Ready).item.id)
        } finally { loader.reset() }
    }
    @Test fun deletionReadFailureHidesDetailAndRetryCanRecover() = runBlocking {
        var broken = true
        val removed = kotlinx.coroutines.flow.MutableStateFlow(false)
        val loader = AiHistoryDetailLoader(this, { _, _ ->
            if (broken) kotlinx.coroutines.flow.flow { throw java.io.IOException("private SQL") } else removed
        }) { "A" }
        try {
            loader.load("record") { AiHistoryEntity(id = "record", userId = "A") }; yield()
            assertEquals(AiHistoryDetailState.Failed, loader.state.value)
            broken = false
            loader.load("record") { AiHistoryEntity(id = "record", userId = "A") }; yield()
            assertTrue(loader.state.value is AiHistoryDetailState.Ready)
        } finally { loader.reset() }
    }
    @Test fun photoReadGuardRejectsDeletedOrChangedAccount() = runBlocking {
        var owner = "A"
        val removed = kotlinx.coroutines.flow.MutableStateFlow(false)
        val loader = AiHistoryDetailLoader(this, { _, _ -> removed }) { owner }
        try {
            loader.load("record") { AiHistoryEntity(id = "record", userId = "A") }; yield()
            loader.ensureAvailable("A", "record")
            owner = "B"
            assertTrue(runCatching { loader.ensureAvailable("A", "record") }.exceptionOrNull() is CancellationException)
            owner = "A"; removed.value = true
            assertTrue(runCatching { loader.ensureAvailable("A", "record") }.exceptionOrNull() is CancellationException)
            assertEquals(AiHistoryDetailState.Missing, loader.state.value)
        } finally { loader.reset() }
    }
}
