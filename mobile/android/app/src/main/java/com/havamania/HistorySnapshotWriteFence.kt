package com.havamania

/** A server snapshot captured before/during a local upload cannot establish absence afterwards. */
internal class HistorySnapshotWriteFence {
    internal class Stamp(val epoch: Any, val writing: Boolean)
    private var epoch = Any()
    private val writers = mutableSetOf<Any>()
    @Synchronized fun capture() = Stamp(epoch, writers.isNotEmpty())
    @Synchronized fun accepts(stamp: Stamp) = !stamp.writing && writers.isEmpty() && stamp.epoch === epoch
    @Synchronized private fun begin(): Any = Any().also { writers.add(it); epoch = Any() }
    @Synchronized private fun finish(ticket: Any) { if (writers.remove(ticket)) epoch = Any() }
    suspend fun <T> write(block: suspend () -> T): T {
        val ticket = begin()
        try { return block() } finally { finish(ticket) }
    }
}
internal object HistorySnapshotWrites { val fence = HistorySnapshotWriteFence() }
