package com.havamania

import androidx.compose.runtime.*

private fun RouteWaypoint.passageKey() = Triple(location, cumulativeDistanceMeters, etaEpochMillis)

internal class RouteWaypointSelection {
    var selected by mutableStateOf<RouteWaypoint?>(null)
    var overlapping by mutableStateOf(emptyList<RouteWaypoint>())

    fun currentSelected(points: List<RouteWaypoint>): RouteWaypoint? = selected?.let { old ->
        points.firstOrNull { it.passageKey() == old.passageKey() } ?: old
    }
    fun currentOverlapping(points: List<RouteWaypoint>): List<RouteWaypoint> = overlapping.map { old ->
        points.firstOrNull { it.passageKey() == old.passageKey() } ?: old
    }
}

/** Metadata updates preserve selection; a different owner, route or passage resets it. */
@Composable
internal fun rememberRouteWaypointSelection(owner: String?, tripId: String?, route: RouteResult?,
    points: List<RouteWaypoint>): RouteWaypointSelection {
    val passages = remember(points) { points.map { it.passageKey() } }
    return remember(owner, tripId, route, passages) { RouteWaypointSelection() }
}
