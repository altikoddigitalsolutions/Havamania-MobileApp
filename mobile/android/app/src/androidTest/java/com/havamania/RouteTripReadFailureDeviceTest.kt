package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class RouteTripReadFailureDeviceTest {
    private fun fixture(source: (String, String) -> Flow<TravelPlan?>, block: (TravelRouteViewModel) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val store = ViewModelStore()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        lateinit var model: TravelRouteViewModel
        try {
            instrumentation.runOnMainSync { model = TravelRouteViewModel(app, source); store.put("route", model) }
            block(model)
        } finally { instrumentation.runOnMainSync { store.clear() } }
    }
    private fun load(model: TravelRouteViewModel) = InstrumentationRegistry.getInstrumentation().runOnMainSync { model.loadTrip("test-trip") }
    private fun waitError(model: TravelRouteViewModel) = runBlocking { withTimeout(10000) { model.errorMessage.first { it != null } } }

    @Test fun readFailureIsRetryableAndRetryCanReachRealMissingState() {
        var attempts = 0
        fixture({ _, _ -> flow<TravelPlan?> { if (++attempts == 1) throw IOException("Controlled local read failure"); emit(null) } }) { model ->
            load(model)
            assertEquals("Seyahat cihazdan yüklenemedi. Tekrar deneyebilirsin.", waitError(model))
            assertFalse(model.tripMissing.value)
            assertNull(model.trip.value); assertNull(model.routeState.value)
            load(model)
            assertEquals("Seyahat bulunamadı.", waitError(model))
            assertTrue(model.tripMissing.value); assertEquals(2, attempts)
        }
    }
    @Test fun sourceConstructionFailureAlsoBecomesRetryableState() = fixture({ _, _ -> throw IOException("Cannot open local source") }) { model ->
        load(model)
        assertEquals("Seyahat cihazdan yüklenemedi. Tekrar deneyebilirsin.", waitError(model))
        assertFalse(model.tripMissing.value)
    }
    @Test fun cancelledReadCannotOverwriteNewInvalidTarget() = runBlocking {
        val entered = CompletableDeferred<Unit>()
        val cancelled = CompletableDeferred<Unit>()
        fixture({ _, _ -> flow<TravelPlan?> { entered.complete(Unit); try { awaitCancellation() } finally { cancelled.complete(Unit) } } }) { model ->
            load(model)
            runBlocking { withTimeout(10000) { entered.await() } }
            InstrumentationRegistry.getInstrumentation().runOnMainSync { model.loadTrip(null) }
            runBlocking { withTimeout(10000) { cancelled.await() } }
            assertEquals("Seyahat bulunamadı.", model.errorMessage.value)
            assertTrue(model.tripMissing.value)
            assertNull(model.trip.value); assertNull(model.routeState.value)
        }
    }
}
