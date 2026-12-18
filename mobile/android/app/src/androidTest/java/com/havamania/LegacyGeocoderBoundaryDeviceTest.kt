package com.havamania

import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

/** Android 12-or-earlier worker/cancellation boundary with a genuinely blocking native-call substitute. */
class LegacyGeocoderBoundaryDeviceTest {
    private fun guard() {
        check(InstrumentationRegistry.getInstrumentation().targetContext.packageName == "com.havamania.qa.lifecycle")
        check(Build.VERSION.SDK_INT < 33)
    }
    @Test fun blockedCallTimesOutAndFullWorkerDoesNotAccumulateMoreCalls() = runBlocking {
        guard()
        val worker = BoundedBlockingLookup(1)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val extra = AtomicInteger()
        try {
            val result = async(start = CoroutineStart.UNDISPATCHED) {
                resolvePlaceNameFallback(500, local = { worker.lookup { entered.countDown(); release.await(); "late" } }, fallback = { "İzmir" })
            }
            assertTrue(entered.await(2, TimeUnit.SECONDS))
            assertEquals("İzmir", withTimeout(2000) { result.await() })
            assertEquals(1L, release.count)
            assertNull(withTimeout(2000) { worker.lookup { extra.incrementAndGet(); "unexpected" } })
            assertEquals(0, extra.get())
        } finally { release.countDown(); worker.close() }
    }
    @Test fun cancellingScreenCanFinishBeforeBlockedLookupReturns() = runBlocking {
        guard()
        val worker = BoundedBlockingLookup(1)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        var remote = 0
        try {
            val job = launch(start = CoroutineStart.UNDISPATCHED) {
                resolvePlaceNameFallback(60000, local = { worker.lookup { entered.countDown(); release.await(); "late" } }, fallback = { remote++; "remote" })
            }
            assertTrue(entered.await(2, TimeUnit.SECONDS))
            withTimeout(2000) { job.cancelAndJoin() }
            assertEquals(0, remote); assertEquals(1L, release.count)
            assertTrue(job.isCancelled)
        } finally { release.countDown(); worker.close() }
    }
}
