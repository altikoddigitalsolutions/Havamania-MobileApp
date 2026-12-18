package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class RouteInvalidTripDeviceTest {
    private fun fixture(block: (TravelRouteViewModel) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val store = ViewModelStore()
        lateinit var model: TravelRouteViewModel
        try {
            instrumentation.runOnMainSync { model = TravelRouteViewModel(app); store.put("route", model) }
            block(model)
        } finally { instrumentation.runOnMainSync { store.clear() } }
    }
    @Test fun invalidTargetsImmediatelyLeaveLoadingWithNoOldRouteData() = fixture { model ->
        for (id in listOf(null, "", " ", "bad\nid", "x".repeat(201))) {
            InstrumentationRegistry.getInstrumentation().runOnMainSync { model.loadTrip(id) }
            assertEquals("Seyahat bulunamadı.", model.errorMessage.value)
            assertTrue(model.tripMissing.value)
            assertNull(model.trip.value); assertNull(model.routeState.value)
            assertTrue(model.waypoints.value.isEmpty())
            assertNull(model.startWeather.value); assertNull(model.endWeather.value)
            assertNull(model.departureMillis.value); assertFalse(model.isAnalyzing.value)
        }
    }
    @Test fun absentValidIdAndLaterNullTargetBothReachMissingState() = fixture { model ->
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync { model.loadTrip("missing-${UUID.randomUUID()}") }
        runBlocking { withTimeout(10000) { model.errorMessage.first { it == "Seyahat bulunamadı." } } }
        instrumentation.runOnMainSync { model.loadTrip(null) }
        assertEquals("Seyahat bulunamadı.", model.errorMessage.value)
            assertTrue(model.tripMissing.value)
        assertNull(model.trip.value); assertNull(model.routeState.value)
    }
}
