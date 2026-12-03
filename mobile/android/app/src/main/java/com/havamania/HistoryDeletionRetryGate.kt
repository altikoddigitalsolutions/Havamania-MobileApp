package com.havamania

import java.io.IOException
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

internal const val HISTORY_RETRY_MAX_SECONDS = 86400L
internal class HistoryDeletionRetryAfter(val seconds: Long) : IOException("Server requested a deletion pause")
internal class HistoryDeletionWaiting : IOException("Sunucunun bekleme süresi dolunca silme yeniden denenecek.")

internal fun historyDeletionRetrySeconds(header: String?, now: Long = System.currentTimeMillis() / 1000): Long {
    val raw = header?.trim().orEmpty()
    if (raw.length > 128) return HISTORY_RETRY_MAX_SECONDS
    if (raw.isNotEmpty() && raw.all { it in '0'..'9' })
        return raw.toLongOrNull()?.coerceIn(0, HISTORY_RETRY_MAX_SECONDS) ?: HISTORY_RETRY_MAX_SECONDS
    val deadline = runCatching { ZonedDateTime.parse(raw, DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond() }.getOrNull()
        ?: return 30L
    return if (deadline <= now.coerceAtLeast(0)) 0L else (deadline - now.coerceAtLeast(0)).coerceAtMost(HISTORY_RETRY_MAX_SECONDS)
}

internal interface HistoryDeletionRetryStorage {
    suspend fun until(owner: String): Long
    suspend fun extend(owner: String, until: Long)
    suspend fun clear(owner: String)
    suspend fun pause(owner: String, seconds: Long, wall: Long) {
        val delay = seconds.coerceIn(0, HISTORY_RETRY_MAX_SECONDS)
        extend(owner, wall.coerceIn(0, Long.MAX_VALUE - delay) + delay)
    }
    suspend fun remaining(owner: String, wall: Long): Long {
        val deadline = until(owner).coerceAtLeast(0)
        val current = wall.coerceAtLeast(0)
        return if (deadline <= current) 0 else (deadline - current).coerceAtMost(HISTORY_RETRY_MAX_SECONDS)
    }
}

/** Shared by foreground and background deletion, with a durable per-owner deadline. */
internal class HistoryDeletionRetryGate(private val storage: HistoryDeletionRetryStorage,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 }) {
    suspend fun remaining(owner: String): Long {
        return storage.remaining(owner, now())
    }

    suspend fun ensureAllowed(owner: String) {
        if (remaining(owner) > 0) throw HistoryDeletionWaiting()
    }
    suspend fun run(owner: String, action: suspend () -> Unit) {
        ensureAllowed(owner)
        try { action() }
        catch (pause: HistoryDeletionRetryAfter) {
            val delay = pause.seconds.coerceIn(0, HISTORY_RETRY_MAX_SECONDS)
            storage.pause(owner, delay, now())
            throw HistoryDeletionWaiting()
        }
    }
}
