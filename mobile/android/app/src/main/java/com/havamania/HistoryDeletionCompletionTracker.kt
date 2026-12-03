package com.havamania

import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

/** Only a persisted, still-current UI intent may be acknowledged by a background queue event. */
internal class HistoryDeletionCompletionTracker(private val currentOwner: () -> String) {
    internal class Ticket(val owner: String, val recordId: String, var accepted: Boolean)
    private var current: Ticket? = null
    fun begin(owner: String, recordId: String, accepted: Boolean = false): Ticket =
        Ticket(owner, recordId, accepted).also { current = it }
    fun accept(ticket: Ticket) {
        if (current === ticket && currentOwner() == ticket.owner) ticket.accepted = true
    }
    fun reset() { current = null }
    suspend fun reconcile(owner: String, isPending: suspend (String) -> Boolean,
        canComplete: () -> Boolean, onCompleted: () -> Unit): Boolean {
        val ticket = current ?: return false
        fun isCurrent() = current === ticket && ticket.accepted && ticket.owner == owner &&
            currentOwner() == owner && canComplete()
        coroutineContext.ensureActive()
        if (!isCurrent() || isPending(ticket.recordId)) return false
        coroutineContext.ensureActive()
        if (!isCurrent()) return false
        current = null
        onCompleted()
        return true
    }
}
