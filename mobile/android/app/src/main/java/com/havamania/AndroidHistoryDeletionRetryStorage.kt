package com.havamania

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Private hashed keys; monotonic time prevents wall-clock edits from changing a live pause. */
internal class AndroidHistoryDeletionRetryStorage(
    context: Context,
    private val clock: () -> CitySyncClock = { CitySyncClocks.capture(context.applicationContext) }
) : HistoryDeletionRetryStorage {
    private val preferences = context.applicationContext.getSharedPreferences("history_deletion_retry", Context.MODE_PRIVATE)
    private companion object { val lock = Any() }
    override suspend fun until(owner: String): Long = withContext(Dispatchers.IO) {
        synchronized(lock) { preferences.getLong(accountOwnerHash(owner), 0) }
    }
    private fun remainingLocked(key: String, time: CitySyncClock): Long {
        if (!preferences.contains(key)) return 0
        val duration = preferences.getLong("$key.duration", HISTORY_RETRY_MAX_SECONDS)
            .coerceIn(0, HISTORY_RETRY_MAX_SECONDS)
        if (duration == 0L) return 0
        val start = preferences.getLong("$key.elapsed", -1)
        val sameBoot = preferences.getString("$key.boot", null) == time.boot
        // After reboot (or legacy migration), restart a bounded pause once: wall time is untrusted.
        if (!sameBoot || start < 0 || start > time.elapsed) {
            check(preferences.edit().putLong("$key.elapsed", time.elapsed)
                .putString("$key.boot", time.boot).putLong("$key.duration", duration).commit())
            return duration
        }
        val left = (duration - (time.elapsed - start)).coerceAtLeast(0)
        if (left == 0L) check(preferences.edit().putLong("$key.duration", 0).commit())
        return left
    }
    override suspend fun remaining(owner: String, wall: Long): Long = withContext(Dispatchers.IO) {
        synchronized(lock) { remainingLocked(accountOwnerHash(owner), clock()) }
    }
    override suspend fun extend(owner: String, until: Long) = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val key = accountOwnerHash(owner)
            val time = clock()
            val duration = maxOf(remainingLocked(key, time),
                if (until <= time.wall) 0 else (until - time.wall).coerceAtMost(HISTORY_RETRY_MAX_SECONDS))
            check(preferences.edit().putLong(key, maxOf(preferences.getLong(key, 0), until))
                .putLong("$key.elapsed", time.elapsed).putString("$key.boot", time.boot)
                .putLong("$key.duration", duration).commit()) { "Deletion retry deadline could not be persisted" }
        }
    }
    override suspend fun pause(owner: String, seconds: Long, wall: Long) = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val key = accountOwnerHash(owner)
            val time = clock()
            val duration = maxOf(remainingLocked(key, time), seconds.coerceIn(0, HISTORY_RETRY_MAX_SECONDS))
            check(preferences.edit().putLong(key, time.wall.coerceIn(0, Long.MAX_VALUE - duration) + duration)
                .putLong("$key.elapsed", time.elapsed).putString("$key.boot", time.boot)
                .putLong("$key.duration", duration).commit()) { "Deletion retry deadline could not be persisted" }
        }
    }
    override suspend fun clear(owner: String) = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val key = accountOwnerHash(owner)
            check(preferences.edit().remove(key).remove("$key.elapsed").remove("$key.boot")
                .remove("$key.duration").commit())
        }
    }
}
