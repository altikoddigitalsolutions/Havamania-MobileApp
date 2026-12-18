package com.havamania

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Reuse names only within this analysis; repeated passages keep their own ETA and weather. */
internal suspend fun resolveRoutePlaceNames(points: List<RouteWaypoint>,
    lookup: suspend (GeoPoint) -> String?): List<RouteWaypoint> {
    val names = mutableMapOf<GeoPoint, String?>()
    return points.map { point ->
        currentCoroutineContext().ensureActive()
        if (!names.containsKey(point.location)) {
            val name = try {
                firstReadablePlaceName(lookup(point.location))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                currentCoroutineContext().ensureActive()
                null
            }
            currentCoroutineContext().ensureActive()
            names[point.location] = name
        }
        point.copy(placeName = names[point.location] ?: "Ara Nokta")
    }
}
