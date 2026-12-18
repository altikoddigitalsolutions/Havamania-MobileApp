package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

/** Production model with controllable source/provider, including a provider ignoring cancellation. */
class RouteLateResultDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)
    private fun plan() = TravelPlan(id = "route-dynamic", city = "Ankara", latitude = 39.9, longitude = 32.8,
        originLatitude = 41.0, originLongitude = 29.0,
        startDate = LocalDate.now().plusDays(2), endDate = LocalDate.now().plusDays(3))
    private suspend fun waitFor(condition: () -> Boolean) = withTimeout(10000) { while (!condition()) delay(20) }
    private suspend fun fixture(source: MutableStateFlow<TravelPlan?>, provider: RouteProvider,
        deviceOrigin: suspend () -> GeoPoint? = { error("Selected origin must not query device location") },
        test: suspend (TravelRouteViewModel) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val store = ViewModelStore()
        lateinit var model: TravelRouteViewModel
        try {
            main {
                model = TravelRouteViewModel(app, tripSource = { _, _ -> source }, deviceOrigin = deviceOrigin, routeProvider = provider)
                store.put("route", model); model.loadTrip("route-dynamic")
            }
            test(model)
        } finally { main { store.clear() } }
    }
    internal class LateProvider : RouteProvider {
        val calls = AtomicInteger()
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult {
            if (calls.incrementAndGet() > 1) return RouteResult.NoRoute
            entered.complete(Unit)
            try {
                return withContext(NonCancellable) {
                    release.await()
                    RouteResult.Success(RoutePath(listOf(origin, destination), 200000.0, 7200.0))
                }
            } finally { finished.complete(Unit) }
        }
    }
    private fun lateResult(removed: Boolean) = runBlocking {
        val original = plan()
        val source = MutableStateFlow<TravelPlan?>(original)
        val provider = LateProvider()
        try {
            fixture(source, provider) { model ->
                withTimeout(10000) { provider.entered.await() }
                main { source.value = if (removed) null else original.copy(latitude = 40.9) }
                if (removed) waitFor { model.trip.value == null && model.tripMissing.value }
                else waitFor { model.trip.value?.latitude == 40.9 && model.routeState.value == RouteResult.NoRoute }
                provider.release.complete(Unit)
                withTimeout(10000) { provider.finished.await() }
                main { }
                instrumentation.waitForIdleSync()
                if (removed) {
                    assertNull(model.trip.value); assertNull(model.routeState.value)
                    assertEquals("Seyahat bulunamadı.", model.errorMessage.value)
                    assertEquals(1, provider.calls.get())
                } else {
                    assertEquals(40.9, model.trip.value!!.latitude, 0.0)
                    assertEquals(RouteResult.NoRoute, model.routeState.value)
                    assertEquals(2, provider.calls.get())
                }
                assertTrue(model.waypoints.value.isEmpty()); assertNull(model.departureMillis.value)
            }
        } finally { provider.release.complete(Unit) }
    }
    @Test fun lateOldRouteCannotReplaceEditedDestinationResult() = lateResult(false)
    @Test fun lateOldRouteCannotRepopulateRemovedTrip() = lateResult(true)

    @Test fun partialOriginEditInvalidatesExistingDeviceOriginRoute() = runBlocking {
        val original = plan().copy(originLatitude = null, originLongitude = null)
        val source = MutableStateFlow<TravelPlan?>(original)
        val gps = AtomicInteger()
        val routes = AtomicInteger()
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult { routes.incrementAndGet(); return RouteResult.NoRoute }
        }
        fixture(source, provider, deviceOrigin = { gps.incrementAndGet(); GeoPoint(41.0, 29.0) }) { model ->
            waitFor { model.routeState.value == RouteResult.NoRoute }
            assertEquals(1, gps.get()); assertEquals(1, routes.get())
            main { source.value = original.copy(originLatitude = 41.5) }
            waitFor { model.inputIssue.value && model.routeState.value is RouteResult.Error }
            assertEquals(1, gps.get()); assertEquals(1, routes.get())
            assertFalse(model.tripMissing.value)
        }
    }
    @Test fun repairingPartialOriginRecalculatesAndClearsInputError() = runBlocking {
        val partial = plan().copy(originLongitude = null)
        val source = MutableStateFlow<TravelPlan?>(partial)
        val calls = AtomicInteger()
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult { calls.incrementAndGet(); return RouteResult.NoRoute }
        }
        fixture(source, provider) { model ->
            waitFor { model.inputIssue.value }
            assertEquals(0, calls.get())
            main { source.value = partial.copy(originLongitude = 29.0) }
            waitFor { model.routeState.value == RouteResult.NoRoute }
            assertFalse(model.inputIssue.value); assertNull(model.errorMessage.value)
            assertEquals(1, calls.get())
        }
    }
}
