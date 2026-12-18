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

class RouteFailureRecoveryDeviceTest {
    private fun main(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)
    private suspend fun waitFor(condition: () -> Boolean) = withTimeout(10000) { while (!condition()) delay(20) }
    private suspend fun fixture(useDeviceOrigin: Boolean = false,
        origin: suspend () -> GeoPoint? = { null }, provider: RouteProvider,
        test: suspend (TravelRouteViewModel, String) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val plan = TravelPlan(id = "route-failure", city = "Ankara", latitude = 39.9, longitude = 32.8,
            originLatitude = if (useDeviceOrigin) null else 41.0,
            originLongitude = if (useDeviceOrigin) null else 29.0,
            startDate = LocalDate.now().plusDays(1), endDate = LocalDate.now().plusDays(1), departureTime = "12:00")
        val source = MutableStateFlow<TravelPlan?>(plan)
        val services = object : RouteAnalysisServices {
            override suspend fun timezone(point: GeoPoint) = "Europe/Istanbul"
            override suspend fun weatherAtBatch(points: List<GeoPoint>, etas: List<Long?>): List<WaypointWeather?> = error("No analysis expected")
            override suspend fun placeName(point: GeoPoint): String? = error("No names expected")
        }
        val store = ViewModelStore()
        lateinit var model: TravelRouteViewModel
        var job: Job? = null
        try {
            main {
                model = TravelRouteViewModel(app, tripSource = { _, _ -> source }, deviceOrigin = origin,
                    routeProvider = provider, analysisServices = services)
                store.put("route", model); job = model.viewModelScope.coroutineContext[Job]
                model.loadTrip(plan.id)
            }
            waitFor { model.routeState.value != null && !model.departureState.value.loading }
            test(model, plan.id)
        } finally { main { store.clear() }; withTimeout(10000) { job?.join() } }
    }
    private fun assertIdle(model: TravelRouteViewModel) {
        assertFalse(model.departureState.value.loading)
        assertNull(model.departureMillis.value)
        assertFalse(model.isAnalyzing.value)
        assertFalse(model.isAnalyzed.value)
    }
    @Test fun noRouteAndReportedErrorClearPendingClock() = runBlocking {
        for (result in listOf(RouteResult.NoRoute, RouteResult.Error("Unavailable"))) {
            val provider = object : RouteProvider {
                override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint) = result
            }
            fixture(provider = provider) { model, _ -> assertEquals(result, model.routeState.value); assertIdle(model) }
        }
    }
    @Test fun missingDeniedAndFailedGpsClearPendingClockWithoutRouting() = runBlocking {
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult = error("GPS failure must not route")
        }
        for (mode in 0..2) fixture(useDeviceOrigin = true, origin = {
            when (mode) { 0 -> null; 1 -> throw SecurityException("Denied"); else -> throw IOException("GPS unavailable") }
        }, provider = provider) { model, _ ->
            assertTrue(model.routeState.value is RouteResult.Error); assertIdle(model)
            assertNotNull(model.errorMessage.value)
        }
    }
    @Test fun unexpectedProviderFailureBecomesRetryableAndReloadRecovers() = runBlocking {
        var calls = 0
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult {
                if (++calls == 1) throw IOException("Unexpected provider failure")
                return RouteResult.Success(RoutePath(listOf(origin, destination), 10000.0, 600.0))
            }
        }
        fixture(provider = provider) { model, id ->
            assertTrue(model.routeState.value is RouteResult.Error); assertIdle(model)
            main { model.loadTrip(id) }
            waitFor { model.routeState.value is RouteResult.Success && model.departureMillis.value != null }
            assertEquals(2, calls)
            assertFalse(model.departureState.value.loading)
            assertNull(model.departureState.value.error)
        }
    }
}
