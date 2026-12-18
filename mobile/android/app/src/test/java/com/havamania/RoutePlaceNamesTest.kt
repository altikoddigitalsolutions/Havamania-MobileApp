package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class RoutePlaceNamesTest {
    private val location = GeoPoint(40.0, 29.0)
    private val first = RouteWaypoint(location, 1000.0, 1000L)

    @Test fun repeatedPassagesReuseNameButPreserveOrderTimeAndWeather() = runBlocking {
        val weather = WaypointWeather(0, 12.0, 12.0, 0, 5.0, 50, RouteRisk.OK, null)
        val second = first.copy(cumulativeDistanceMeters = 3000.0, etaEpochMillis = 4000L, weather = weather)
        var calls = 0
        val result = resolveRoutePlaceNames(listOf(first, second)) { calls++; " Bursa " }
        assertEquals(1, calls)
        assertEquals(listOf(first.copy(placeName = "Bursa"), second.copy(placeName = "Bursa")), result)
    }
    @Test fun nearbyCoordinatesStayDistinctAndEachAnalysisRefreshesNames() = runBlocking {
        val nearby = first.copy(location = GeoPoint(40.00001, 29.0))
        var calls = 0
        repeat(2) { analysis ->
            val result = resolveRoutePlaceNames(listOf(first, nearby)) { calls++; "Ad $analysis $calls" }
            assertNotEquals(result[0].placeName, result[1].placeName)
            assertTrue(result.all { it.placeName!!.startsWith("Ad $analysis") })
        }
        assertEquals(4, calls)
    }
    @Test fun missingAndFailedNamesAreNotRetriedForEveryPassage() = runBlocking {
        for (mode in 0..2) {
            var calls = 0
            val result = resolveRoutePlaceNames(listOf(first, first.copy(etaEpochMillis = 5000L))) {
                calls++
                when (mode) { 0 -> null; 1 -> " "; else -> throw IOException("Unavailable") }
            }
            assertEquals(1, calls)
            assertTrue(result.all { it.placeName == "Ara Nokta" })
        }
    }
    @Test fun cancellationAfterLateLookupStopsBeforeNextCoordinate() = runBlocking {
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        var calls = 0
        val job = launch {
            resolveRoutePlaceNames(listOf(first, first.copy(location = GeoPoint(41.0, 29.0)))) {
                calls++; entered.complete(Unit)
                withContext(NonCancellable) { release.await() }
                "Late name"
            }
            fail("Cancelled analysis must not publish names")
        }
        withTimeout(3000) { entered.await() }
        job.cancel(); release.complete(Unit)
        withTimeout(3000) { job.join() }
        assertTrue(job.isCancelled)
        assertEquals(1, calls)
    }
}
