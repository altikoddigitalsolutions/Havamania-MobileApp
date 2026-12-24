package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Test

class RouteClockRecoveryDeviceTest {
    private fun main(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)
    private suspend fun waitFor(timeout: Long = 10000, condition: () -> Boolean) =
        withTimeout(timeout) { while (!condition()) delay(20) }
    private class Services(var mode: String) : RouteAnalysisServices {
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val lateFinished = CompletableDeferred<Unit>()
        var weatherCalls = 0
        override suspend fun timezone(point: GeoPoint): String? {
            val current = mode
            entered.complete(Unit)
            return when (current) {
                "missing" -> null
                "invalid" -> "Invalid/Timezone"
                "failure" -> throw IOException("Controlled timezone failure")
                "timeout" -> awaitCancellation()
                "late" -> try { withContext(NonCancellable) { release.await() }; "UTC" }
                    finally { lateFinished.complete(Unit) }
                else -> "Europe/Istanbul"
            }
        }
        override suspend fun weatherAtBatch(points: List<GeoPoint>, etas: List<Long?>): List<WaypointWeather?> {
            weatherCalls++; return points.map { null }
        }
        override suspend fun placeName(point: GeoPoint): String? = error("No names expected")
    }
    private suspend fun fixture(services: Services,
        test: suspend (TravelRouteViewModel, MutableStateFlow<TravelPlan?>) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val day = LocalDate.now().plusDays(1)
        val plan = TravelPlan(id = "clock-recovery", city = "Ankara", latitude = 39.9, longitude = 32.8,
            originLatitude = 41.0, originLongitude = 29.0, startDate = day, endDate = day, departureTime = "12:00")
        val source = MutableStateFlow<TravelPlan?>(plan)
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult =
                RouteResult.Success(RoutePath(listOf(origin, destination), 10000.0, 600.0))
        }
        val store = ViewModelStore()
        lateinit var model: TravelRouteViewModel
        var job: Job? = null
        try {
            main {
                model = TravelRouteViewModel(app, tripSource = { _, _ -> source }, routeProvider = provider, analysisServices = services)
                store.put("route", model); job = model.viewModelScope.coroutineContext[Job]
                model.loadTrip(plan.id)
            }
            withTimeout(10000) { services.entered.await() }
            test(model, source)
        } finally { services.release.complete(Unit); main { store.clear() }; withTimeout(10000) { job?.join() } }
    }
    private suspend fun assertBlockedAndRecover(model: TravelRouteViewModel, services: Services) {
        waitFor(15000) { !model.departureState.value.loading }
        assertTrue(model.routeState.value is RouteResult.Success)
        assertNotNull(model.departureState.value.error)
        assertNull(model.departureState.value.clock); assertNull(model.departureMillis.value)
        lateinit var attempt: Job
        main { attempt = model.viewModelScope.launch { model.analyzeWeather() } }
        withTimeout(3000) { attempt.join() }
        assertEquals(0, services.weatherCalls); assertFalse(model.isAnalyzing.value)
        main { services.mode = "ready"; model.loadTrip("clock-recovery") }
        waitFor { model.departureState.value.clock != null && !model.departureState.value.loading }
        assertEquals("Europe/Istanbul", model.departureState.value.clock!!.zone.id)
        assertNotNull(model.departureMillis.value); assertNull(model.departureState.value.error)
    }
    @Test fun missingInvalidAndFailedTimezoneBlockWeatherButReloadRecovers() = runBlocking {
        for (mode in listOf("missing", "invalid", "failure")) {
            val services = Services(mode)
            fixture(services) { model, _ -> assertBlockedAndRecover(model, services) }
        }
    }
    @Test fun tenSecondTimezoneTimeoutClearsLoadingAndAllowsRetry() = runBlocking {
        val services = Services("timeout")
        fixture(services) { model, _ -> assertBlockedAndRecover(model, services) }
    }
    @Test fun lateTimezoneCannotOverwriteClockOfChangedRoute() = runBlocking {
        val services = Services("late")
        fixture(services) { model, source ->
            main { services.mode = "ready"; source.value = source.value!!.copy(originLatitude = 40.0) }
            waitFor { model.trip.value?.originLatitude == 40.0 && model.departureState.value.clock != null }
            val clock = model.departureState.value.clock
            main { services.release.complete(Unit) }
            withTimeout(3000) { services.lateFinished.await() }
            main { }
            assertEquals("Europe/Istanbul", clock!!.zone.id)
            assertEquals(clock, model.departureState.value.clock)
            assertEquals(clock.departure.toEpochMilli(), model.departureMillis.value)
            assertFalse(model.departureState.value.loading)
        }
    }
}
