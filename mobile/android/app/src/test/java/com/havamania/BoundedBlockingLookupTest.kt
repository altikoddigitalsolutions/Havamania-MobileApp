package com.havamania

import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class BoundedBlockingLookupTest {
    @Test fun timeoutReturnsWhileNativeWorkerIsStillBlocked() = runBlocking {
        val worker = BoundedBlockingLookup(1)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        try {
            val result = async(start = CoroutineStart.UNDISPATCHED) {
                resolvePlaceNameFallback(500, local = { worker.lookup { entered.countDown(); release.await(); "late" } }, fallback = { "remote" })
            }
            assertTrue(entered.await(2, TimeUnit.SECONDS))
            assertEquals("remote", withTimeout(2000) { result.await() })
            assertEquals(1L, release.count)
        } finally { release.countDown(); worker.close() }
    }
    @Test fun twoHungCallsCannotCreateAQueueOrThirdWorker() = runBlocking {
        val worker = BoundedBlockingLookup(2)
        val entered = CountDownLatch(2)
        val release = CountDownLatch(1)
        val extraCalls = AtomicInteger()
        try {
            val jobs = (1..2).map { async(start = CoroutineStart.UNDISPATCHED) { worker.lookup { entered.countDown(); release.await(); "late" } } }
            assertTrue(entered.await(2, TimeUnit.SECONDS))
            jobs.forEach { it.cancelAndJoin() }
            assertNull(withTimeout(2000) { worker.lookup { extraCalls.incrementAndGet(); "unexpected" } })
            assertEquals(0, extraCalls.get()); assertEquals(1L, release.count)
        } finally { release.countDown(); worker.close() }
    }
    @Test fun cancellationDoesNotWaitForBlockingCallOrStartFallback() = runBlocking {
        val worker = BoundedBlockingLookup(1)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        var fallback = 0
        try {
            val job = launch(start = CoroutineStart.UNDISPATCHED) {
                resolvePlaceNameFallback(60000, local = { worker.lookup { entered.countDown(); release.await(); "late" } }, fallback = { fallback++; "remote" })
            }
            assertTrue(entered.await(2, TimeUnit.SECONDS))
            withTimeout(2000) { job.cancelAndJoin() }
            assertTrue(job.isCancelled); assertEquals(0, fallback); assertEquals(1L, release.count)
        } finally { release.countDown(); worker.close() }
    }
    @Test fun nativeExceptionBecomesMissingResultAndUsesFallback() = runBlocking {
        val worker = BoundedBlockingLookup(1)
        try {
            assertEquals("remote", resolvePlaceNameFallback(local = { worker.lookup<String> { throw IOException("native failure") } }, fallback = { "remote" }))
        } finally { worker.close() }
    }
    @Test fun closedWorkerRejectsWorkWithoutExecutingIt() = runBlocking {
        val worker = BoundedBlockingLookup(1)
        worker.close()
        var calls = 0
        assertNull(worker.lookup { calls++; "unexpected" })
        assertEquals(0, calls)
    }
}
