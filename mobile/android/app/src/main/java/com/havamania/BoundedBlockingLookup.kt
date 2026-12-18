package com.havamania

import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.SynchronousQueue
import java.util.concurrent.ThreadFactory
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** No queue: at most maxWorkers native calls may remain blocked after their callers cancel. */
internal class BoundedBlockingLookup(maxWorkers: Int = 2) : AutoCloseable {
    private val sequence = AtomicInteger()
    private val executor = ThreadPoolExecutor(0, maxWorkers, 30, TimeUnit.SECONDS, SynchronousQueue<Runnable>(),
        ThreadFactory { work -> Thread(work, "havamania-geocoder-${sequence.incrementAndGet()}").apply { isDaemon = true } })

    suspend fun <T> lookup(block: () -> T?): T? = suspendCancellableCoroutine { continuation ->
        if (!continuation.isActive) return@suspendCancellableCoroutine
        try {
            executor.execute {
                if (continuation.isActive) {
                    val result = try { block() } catch (_: Exception) { null }
                    if (continuation.isActive) continuation.resume(result)
                }
            }
        } catch (_: RejectedExecutionException) {
            if (continuation.isActive) continuation.resume(null)
        }
    }

    override fun close() { executor.shutdownNow() }
}

/** Shared across geocoder instances; a hung platform call cannot grow a new thread per lookup. */
internal object LegacyGeocoderWork {
    private val worker = BoundedBlockingLookup(2)
    suspend fun <T> lookup(block: () -> T?): T? = worker.lookup(block)
}
