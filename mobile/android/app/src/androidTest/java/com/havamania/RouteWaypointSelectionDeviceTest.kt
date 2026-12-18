package com.havamania

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style

/** Production selection state, marker hit listener and details/dialog on an offline native MapLibre map. */
class RouteWaypointSelectionDeviceTest {
    @get:Rule val compose = createComposeRule()
    private val point = GeoPoint(40.0, 29.0)
    private fun sample(temp: Double) = WaypointWeather(0, temp, temp, 0, 5.0, 50, RouteRisk.OK, null, isDay = true, windGustKmh = 6.0)
    private class Fixture(initial: List<RouteWaypoint>) {
        val points = mutableStateOf(initial)
        val owner = mutableStateOf("A")
        val route = mutableStateOf<RouteResult?>(RouteResult.Success(RoutePath(listOf(initial.first().location, GeoPoint(40.1, 29.1)), 4000.0, 3600.0)))
        var map by mutableStateOf<MapLibreMap?>(null)
        val markers = mutableMapOf<Long, RouteWaypoint>()
        lateinit var selection: RouteWaypointSelection
    }
    private fun fixture(initial: List<RouteWaypoint>): Fixture {
        val state = Fixture(initial)
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                MapLibre.getInstance(LocalContext.current, null, WellKnownTileServer.MapLibre)
                val view = rememberMapViewWithLifecycle()
                val selection = rememberRouteWaypointSelection(state.owner.value, "trip", state.route.value, state.points.value)
                state.selection = selection
                Column {
                    AndroidView(factory = { view }, modifier = Modifier.size(300.dp).testTag("selection-map"))
                    selection.currentSelected(state.points.value)?.let { waypoint ->
                        RouteWaypointDetailCard(waypoint, analyzed = true, onClose = { selection.selected = null })
                    }
                }
                RouteMarkerSelection(state.map, state.markers) { matches ->
                    if (matches.size == 1) selection.selected = matches.single() else selection.overlapping = matches
                }
                if (selection.overlapping.isNotEmpty()) {
                    RoutePassageDialog(selection.currentOverlapping(state.points.value),
                        onDismiss = { selection.overlapping = emptyList() }) {
                        selection.overlapping = emptyList(); selection.selected = it
                    }
                }
                LaunchedEffect(view) {
                    view.getMapAsync { ready ->
                        ready.setStyle(Style.Builder().fromJson("""{"version":8,"sources":{},"layers":[]}""")) { state.map = ready }
                    }
                }
                LaunchedEffect(state.map, state.points.value) {
                    state.map?.let { map ->
                        map.clear(); state.markers.clear()
                        state.points.value.forEach { waypoint ->
                            val marker = map.addMarker(MarkerOptions().position(LatLng(waypoint.location.latitude, waypoint.location.longitude)))
                            state.markers[marker.id] = waypoint
                        }
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(point.latitude, point.longitude), 13.0))
                    }
                }
            }
        }
        compose.waitUntil(15000) { state.map != null && state.markers.size == initial.size }
        return state
    }
    private fun tapMarker() = compose.onNodeWithTag("selection-map").performTouchInput { click(center - Offset(0f, 12.dp.toPx())) }

    @Test fun nameAndWeatherUpdateKeepOpenDetailButNewPassageOrRouteClosesIt() {
        val first = RouteWaypoint(point, 1000.0, 1000L, "İlk ad", sample(20.0))
        val state = fixture(listOf(first))
        tapMarker()
        compose.waitUntil(5000) { state.selection.selected != null }
        compose.onNodeWithText("İlk ad").assertIsDisplayed()
        compose.runOnIdle { state.points.value = listOf(first.copy(placeName = "Güncel durak", weather = sample(12.0))) }
        compose.onNodeWithText("Güncel durak").assertIsDisplayed()
        compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertIsDisplayed()
        compose.runOnIdle { assertEquals(12.0, state.selection.currentSelected(state.points.value)!!.weather!!.temperatureC!!, 0.0) }
        compose.runOnIdle { state.points.value = state.points.value.map { it.copy(etaEpochMillis = 2000L) } }
        compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertDoesNotExist()
        tapMarker()
        compose.waitUntil(5000) { state.selection.selected != null }
        compose.onNodeWithText("Güncel durak").assertIsDisplayed()
        compose.runOnIdle { state.route.value = RouteResult.NoRoute }
        compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertDoesNotExist()
    }
    @Test fun overlappingPassagesKeepUpdatedCandidatesAndOwnerChangeClosesDetail() {
        val first = RouteWaypoint(point, 1000.0, 1000L, "Birinci", sample(20.0))
        val second = first.copy(cumulativeDistanceMeters = 2000.0, etaEpochMillis = 3000L, placeName = "İkinci")
        val state = fixture(listOf(first, second))
        tapMarker()
        compose.waitUntil(5000) { state.selection.overlapping.size == 2 }
        compose.onNodeWithText("Bu noktadan geçişler").assertIsDisplayed()
        compose.runOnIdle {
            state.points.value = listOf(first.copy(placeName = "Birinci güncel"), second.copy(placeName = "İkinci güncel", weather = sample(10.0)))
        }
        compose.onNodeWithText("Bu noktadan geçişler").assertIsDisplayed()
        compose.onNodeWithText("2. geçiş", substring = true).performClick()
        compose.onNodeWithText("İkinci güncel").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(2000.0, state.selection.selected!!.cumulativeDistanceMeters, 0.0)
            assertEquals(10.0, state.selection.currentSelected(state.points.value)!!.weather!!.temperatureC!!, 0.0)
            state.owner.value = "B"
        }
        compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertDoesNotExist()
    }
}
