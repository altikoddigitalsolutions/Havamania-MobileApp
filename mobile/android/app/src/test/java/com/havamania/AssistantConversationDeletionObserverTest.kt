package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class AssistantConversationDeletionObserverTest {
    @Test fun deletionClearsOnceAndNewUnsavedConversationDoesNotKeepResetting() = runBlocking {
        var conversation = "saved"
        val saved = MutableStateFlow(false)
        val fresh = MutableStateFlow(false)
        var cleared = 0
        lateinit var observer: AssistantConversationDeletionObserver
        observer = AssistantConversationDeletionObserver(this, { "A" }, { conversation },
            { _, id -> if (id == "saved") saved else fresh }, {
                cleared++; conversation = "fresh"; observer.watch("A", conversation)
            }, { fail("Unexpected failure") })
        observer.watch("A", "saved"); yield()
        saved.value = true; yield(); yield()
        assertEquals(1, cleared)
        saved.value = false; saved.value = true; yield()
        assertEquals(1, cleared)
        observer.reset()
    }
    @Test fun oldAccountEventNeverClearsTheNewAccount() = runBlocking {
        var owner = "A"
        val a = MutableStateFlow(false)
        val b = MutableStateFlow(false)
        val cleared = mutableListOf<String>()
        val observer = AssistantConversationDeletionObserver(this, { owner }, { "same-id" },
            { uid, _ -> if (uid == "A") a else b }, { cleared.add(owner) }, {})
        observer.watch("A", "same-id"); yield()
        owner = "B"; a.value = true; yield()
        assertTrue(cleared.isEmpty())
        observer.watch("B", "same-id"); yield(); b.value = true; yield()
        assertEquals(listOf("B"), cleared)
        observer.reset()
    }
    @Test fun oldConversationEventCannotClearTheReplacement() = runBlocking {
        var conversation = "old"
        val removed = MutableStateFlow(false)
        var cleared = false
        val observer = AssistantConversationDeletionObserver(this, { "A" }, { conversation },
            { _, _ -> removed }, { cleared = true }, {})
        observer.watch("A", "old"); yield()
        conversation = "new"; removed.value = true; yield()
        assertFalse(cleared)
        observer.reset()
    }
    @Test fun resetRejectsLateNonCooperativeRead() = runBlocking {
        val gate = CompletableDeferred<Boolean>()
        var published = false
        val observer = AssistantConversationDeletionObserver(this, { "A" }, { "id" },
            { _, _ -> flow { val value = withContext(NonCancellable) { gate.await() }; emit(value) } },
            { published = true }, { published = true })
        observer.watch("A", "id"); yield(); observer.reset()
        gate.complete(true); yield(); yield()
        assertFalse(published)
    }
    @Test fun lateReplyIsRejectedIfDeletionArrivesBeforePublication() = runBlocking {
        var deleted = false
        var clears = 0
        suspend fun guard() = ensureAssistantConversationAvailable("A", "id", { "A" }, { "id" },
            { deleted }, { clears++ })
        guard() // before network work
        deleted = true
        val result = runCatching { guard() }
        assertTrue(result.exceptionOrNull() is CancellationException)
        assertEquals(1, clears)
    }
    @Test fun accountChangeDuringDatabaseReadDoesNotResetTheNewAccount() = runBlocking {
        var owner = "A"
        var cleared = false
        val result = runCatching { ensureAssistantConversationAvailable("A", "id", { owner }, { "id" },
            { owner = "B"; true }, { cleared = true }) }
        assertTrue(result.exceptionOrNull() is CancellationException)
        assertFalse(cleared)
    }
    @Test fun databaseFailureBlocksWorkWithSafeMessage() = runBlocking {
        val result = runCatching { ensureAssistantConversationAvailable("A", "id", { "A" }, { "id" },
            { throw IOException("private SQL / path") }, { fail("Not confirmed deleted") }) }
        assertTrue(result.exceptionOrNull() is IOException)
        assertFalse(result.exceptionOrNull()!!.message!!.contains("private"))
    }
    @Test fun failedObserverReportsOnlyItsCurrentSessionAndCanBeRestarted() = runBlocking {
        var error = 0
        var removed = 0
        var fail = true
        val observer = AssistantConversationDeletionObserver(this, { "A" }, { "id" },
            { _, _ -> if (fail) flow { throw IOException() } else flowOf(true) }, { removed++ }, { error++ })
        observer.watch("A", "id"); yield()
        assertEquals(1, error)
        fail = false; observer.watch("A", "id"); yield()
        assertEquals(1, removed)
        observer.reset()
    }
}
