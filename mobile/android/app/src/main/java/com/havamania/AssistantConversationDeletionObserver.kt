package com.havamania

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

/** Late database events must never clear another account's or another conversation's screen. */
internal class AssistantConversationDeletionObserver(
    private val scope: CoroutineScope,
    private val currentOwner: () -> String,
    private val currentConversation: () -> String,
    private val deleted: (String, String) -> Flow<Boolean>,
    private val onDeleted: () -> Unit,
    private val onError: () -> Unit
) {
    private var job: Job? = null
    private var generation = 0L
    fun reset() { generation++; job?.cancel(); job = null }
    fun watch(owner: String, conversation: String) {
        reset()
        val epoch = generation
        fun isCurrent() = generation == epoch && owner == currentOwner() && conversation == currentConversation()
        val next = scope.launch(start = CoroutineStart.LAZY) {
            try {
                if (!isCurrent()) return@launch
                if (deleted(owner, conversation).firstOrNull { it } == null) return@launch
                coroutineContext.ensureActive()
                if (isCurrent()) onDeleted()
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                coroutineContext.ensureActive()
                if (isCurrent()) onError()
            }
        }
        job = next
        next.start()
    }
}

/** Check again around suspended work, even if the database invalidation arrives late. */
internal suspend fun ensureAssistantConversationAvailable(
    owner: String, conversation: String,
    currentOwner: () -> String, currentConversation: () -> String,
    isDeleted: suspend () -> Boolean, onDeleted: () -> Unit
) {
    val context = coroutineContext
    fun checkSession() {
        context.ensureActive()
        if (owner != currentOwner() || conversation != currentConversation())
            throw CancellationException("Conversation changed")
    }
    checkSession()
    val removed = try { isDeleted() }
    catch (cancelled: CancellationException) { throw cancelled }
    catch (_: Exception) { throw IOException("Sohbet durumu doğrulanamadı. Tekrar deneyin.") }
    checkSession()
    if (removed) {
        onDeleted()
        throw CancellationException("Conversation removed")
    }
}
