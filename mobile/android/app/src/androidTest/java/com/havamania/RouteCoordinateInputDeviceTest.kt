package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class RouteCoordinateInputDeviceTest {
    private val date = LocalDate.now().plusDays(2)
    private val base = TravelPlan(id = "coordinate-test", city = "Ankara", latitude = 39.9, longitude = 32.8,
        startDate = date, endDate = date)
    private fun rejects(plan: TravelPlan) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val store = ViewModelStore()
        val locationCalls = AtomicInteger()
        lateinit var model: TravelRouteViewModel
        try {
            instrumentation.runOnMainSync {
                model = TravelRouteViewModel(app, tripSource = { _, _ -> flowOf(plan) },
                    deviceOrigin = { locationCalls.incrementAndGet(); null })
                store.put("route", model); model.loadTrip(plan.id)
            }
            runBlocking { withTimeout(10000) { model.errorMessage.first { it != null } } }
            assertTrue(model.inputIssue.value)
            assertFalse(model.tripMissing.value)
            assertEquals(plan, model.trip.value)
            assertTrue(model.routeState.value is RouteResult.Error)
            assertEquals(0, locationCalls.get())
            assertTrue(model.waypoints.value.isEmpty()); assertNull(model.departureMillis.value)
        } finally { instrumentation.runOnMainSync { store.clear() } }
    }
    @Test fun unresolvedAndNonFiniteDestinationsFailBeforeGpsOrRouting() {
        rejects(base.copy(latitude = 0.0, longitude = 0.0))
        rejects(base.copy(latitude = Double.NaN))
        rejects(base.copy(longitude = Double.POSITIVE_INFINITY))
        rejects(base.copy(latitude = 91.0))
    }
    @Test fun invalidNamedOriginFailsWithoutSubstitutingCurrentLocation() =
        rejects(base.copy(originCity = "İstanbul", originLatitude = 100.0, originLongitude = 29.0))
    @Test fun partialUnnamedOriginCannotUseCurrentLocation() = rejects(base.copy(originLatitude = 41.0))
}
