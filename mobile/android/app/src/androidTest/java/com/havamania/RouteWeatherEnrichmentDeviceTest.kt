package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Test

class RouteWeatherEnrichmentDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)
    private suspend fun waitFor(condition: () -> Boolean) = withTimeout(10000) { while (!condition()) delay(20) }
    private class Services(var mode: String) : RouteAnalysisServices {
        val weatherEntered = CompletableDeferred<Unit>()
        val weatherRelease = CompletableDeferred<Unit>()
        val nameEntered = CompletableDeferred<Unit>()
        val nameRelease = CompletableDeferred<Unit>()
        val nameCalls = AtomicInteger()
        val sample = WaypointWeather(0, 20.0, 20.0, 0, 5.0, 50, RouteRisk.OK, null, isDay = true, windGustKmh = 6.0)
        override suspend fun timezone(point: GeoPoint) = "UTC"
        override suspend fun weatherAtBatch(points: List<GeoPoint>, etas: List<Long?>): List<WaypointWeather?> {
            weatherEntered.complete(Unit)
            if (mode == "weather") withContext(NonCancellable) { weatherRelease.await() }
            if (mode == "empty") return points.map { null }
            if (mode == "weatherFailure") throw IOException("Controlled refresh failure")
            if (mode == "short") return points.dropLast(1).map { sample }
            if (mode == "extra") return points.map { sample } + sample
            if (mode == "partial") return points.mapIndexed { index, _ -> if (index == 0 || index == points.lastIndex) sample else null }
            return points.map { sample }
        }
        override suspend fun placeName(point: GeoPoint): String? {
            nameCalls.incrementAndGet(); nameEntered.complete(Unit)
            if (mode == "failure") throw IOException("Controlled geocoding failure")
            if (mode == "names") withContext(NonCancellable) { nameRelease.await() }
            return "Yeni ad"
        }
    }
    private suspend fun fixture(services: Services, test: suspend (TravelRouteViewModel, MutableStateFlow<TravelPlan?>) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val departure = LocalDateTime.now(ZoneOffset.UTC).plusHours(2)
        val plan = TravelPlan(id = "weather-progress", city = "Ankara", latitude = 39.9, longitude = 32.8,
            originLatitude = 41.0, originLongitude = 29.0, startDate = departure.toLocalDate(),
            endDate = departure.toLocalDate().plusDays(1), departureTime = departure.format(DateTimeFormatter.ofPattern("HH:mm")))
        val source = MutableStateFlow<TravelPlan?>(plan)
        val store = ViewModelStore()
        var modelJob: Job? = null
        lateinit var model: TravelRouteViewModel
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult =
                RouteResult.Success(RoutePath(listOf(origin, GeoPoint(40.5, 30.0), destination), 300000.0, 7200.0))
        }
        try {
            main {
                model = TravelRouteViewModel(app, tripSource = { _, _ -> source }, routeProvider = provider, analysisServices = services)
                store.put("route", model); modelJob = model.viewModelScope.coroutineContext[Job]
                model.loadTrip(plan.id)
            }
            waitFor { model.routeState.value is RouteResult.Success && model.departureMillis.value != null }
            test(model, source)
        } finally {
            services.nameRelease.complete(Unit); services.weatherRelease.complete(Unit)
            main { store.clear() }; withTimeout(10000) { modelJob?.join() }
        }
    }
    private fun analyze(model: TravelRouteViewModel): Job {
        lateinit var job: Job
        main { job = model.viewModelScope.launch { model.analyzeWeather() } }
        return job
    }
    private fun assertCleared(model: TravelRouteViewModel) {
        assertNull(model.trip.value); assertNull(model.startWeather.value); assertNull(model.endWeather.value)
        assertTrue(model.waypoints.value.isEmpty()); assertFalse(model.isAnalyzed.value)
        assertFalse(model.isAnalyzing.value); assertNull(model.analysisError.value)
    }
    @Test fun weatherIsVisibleWhilePlaceNamesAreStillPending() = runBlocking {
        val services = Services("names")
        fixture(services) { model, _ ->
            val job = analyze(model)
            withTimeout(10000) { services.nameEntered.await() }
            assertTrue(model.isAnalyzed.value); assertTrue(model.isAnalyzing.value)
            assertEquals(services.sample, model.startWeather.value); assertEquals(services.sample, model.endWeather.value)
            assertTrue(model.waypoints.value.isNotEmpty()); assertNull(model.analysisError.value)
            val pending = model.waypoints.value
            services.nameRelease.complete(Unit); withTimeout(10000) { job.join() }
            assertEquals(pending.map { it.copy(placeName = "Yeni ad") }, model.waypoints.value)
            assertEquals(pending.map { it.location }.distinct().size, services.nameCalls.get())
            assertFalse(model.isAnalyzing.value)
        }
    }
    @Test fun lateNamesCannotRestoreWeatherAfterTripRemoval() = runBlocking {
        val services = Services("names")
        fixture(services) { model, source ->
            val job = analyze(model)
            withTimeout(10000) { services.nameEntered.await() }
            assertNotNull(model.startWeather.value)
            main { source.value = null }
            waitFor { model.trip.value == null && model.tripMissing.value }
            assertCleared(model)
            services.nameRelease.complete(Unit); withTimeout(10000) { job.join() }
            assertCleared(model)
            assertEquals(1, services.nameCalls.get())
        }
    }
    @Test fun lateWeatherCannotPublishAfterTripRemoval() = runBlocking {
        val services = Services("weather")
        fixture(services) { model, source ->
            val job = analyze(model)
            withTimeout(10000) { services.weatherEntered.await() }
            main { source.value = null }
            waitFor { model.trip.value == null && model.tripMissing.value }
            services.weatherRelease.complete(Unit); withTimeout(10000) { job.join() }
            assertCleared(model); assertEquals(0, services.nameCalls.get())
        }
    }
    @Test fun placeNameFailureDoesNotDiscardAvailableWeather() = runBlocking {
        val services = Services("failure")
        fixture(services) { model, _ ->
            val job = analyze(model); withTimeout(10000) { job.join() }
            assertTrue(model.isAnalyzed.value); assertNull(model.analysisError.value)
            assertEquals(services.sample, model.startWeather.value); assertEquals(services.sample, model.endWeather.value)
            assertTrue(services.nameCalls.get() > 0)
            assertTrue(model.waypoints.value.isNotEmpty())
            assertTrue(model.waypoints.value.all { it.placeName == "Ara Nokta" })
        }
    }
    @Test fun newAnalysisRefreshesPlaceNamesInsteadOfKeepingPreviousCache() = runBlocking {
        val services = Services("ready")
        fixture(services) { model, _ ->
            withTimeout(10000) { analyze(model).join() }
            val firstCalls = services.nameCalls.get()
            assertTrue(firstCalls > 0)
            assertEquals(model.waypoints.value.map { it.location }.distinct().size, firstCalls)
            withTimeout(10000) { analyze(model).join() }
            assertEquals(firstCalls * 2, services.nameCalls.get())
            assertTrue(model.isAnalyzed.value)
            assertNull(model.analysisError.value)
        }
    }
    @Test fun failedRefreshPreservesPreviousAnalysisAndRetryCanReplaceIt() = runBlocking {
        for (failure in listOf("empty", "weatherFailure")) {
            val services = Services("ready")
            fixture(services) { model, _ ->
                withTimeout(10000) { analyze(model).join() }
                val previous = model.waypoints.value
                val namesBefore = services.nameCalls.get()
                main { services.mode = failure }
                withTimeout(10000) { analyze(model).join() }
                assertTrue(model.isAnalyzed.value); assertFalse(model.isAnalyzing.value)
                assertNotNull(model.analysisError.value)
                assertEquals(previous, model.waypoints.value)
                assertEquals(services.sample, model.startWeather.value)
                assertEquals(services.sample, model.endWeather.value)
                assertEquals(namesBefore, services.nameCalls.get())
                main { services.mode = "ready" }
                withTimeout(10000) { analyze(model).join() }
                assertNull(model.analysisError.value)
                assertFalse(model.isAnalyzing.value)
                assertTrue(services.nameCalls.get() > namesBefore)
            }
        }
    }
    @Test fun mismatchedBatchDoesNotPublishAnAnalysisOrStartNameLookups() = runBlocking {
        for (mode in listOf("short", "extra")) {
            val services = Services(mode)
            fixture(services) { model, _ ->
                withTimeout(10000) { analyze(model).join() }
                assertFalse(model.isAnalyzed.value); assertFalse(model.isAnalyzing.value)
                assertNotNull(model.analysisError.value)
                assertNull(model.startWeather.value); assertNull(model.endWeather.value)
                assertTrue(model.waypoints.value.all { it.weather == null })
                assertEquals(0, services.nameCalls.get())
            }
        }
    }
    @Test fun partialWeatherKeepsEndpointDataAndMarksMissingIntermediateForecasts() = runBlocking {
        val services = Services("partial")
        fixture(services) { model, _ ->
            withTimeout(10000) { analyze(model).join() }
            assertTrue(model.isAnalyzed.value); assertTrue(model.hasIncompleteForecast.value)
            assertNull(model.analysisError.value)
            assertEquals(services.sample, model.startWeather.value)
            assertEquals(services.sample, model.endWeather.value)
            assertTrue(model.waypoints.value.isNotEmpty())
            assertTrue(model.waypoints.value.all { it.weather == null })
        }
    }
}
