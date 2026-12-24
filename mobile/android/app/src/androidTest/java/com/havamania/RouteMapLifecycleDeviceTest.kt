package com.havamania

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

class RouteMapLifecycleDeviceTest {
    @get:Rule val compose = createComposeRule()
    private class Owner : LifecycleOwner {
        val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle get() = registry
    }
    private fun verifyReentry(swapOwner: Boolean) {
        lateinit var firstOwner: Owner
        lateinit var secondOwner: Owner
        compose.runOnIdle {
            firstOwner = Owner().also { it.registry.currentState = Lifecycle.State.RESUMED }
            secondOwner = Owner().also { it.registry.currentState = Lifecycle.State.RESUMED }
        }
        var owner by mutableStateOf<LifecycleOwner>(firstOwner)
        var visible by mutableStateOf(true)
        var currentView: MapView? = null
        var readyView: MapView? = null
        var taps = 0
        compose.setContent {
            MapLibre.getInstance(LocalContext.current, null, WellKnownTileServer.MapLibre)
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                if (visible) {
                    val view = rememberMapViewWithLifecycle()
                    currentView = view
                    RouteMapSurface(view, Modifier.size(300.dp).testTag("lifecycle-map"))
                    LaunchedEffect(view) {
                        view.getMapAsync { map ->
                            map.setStyle(Style.Builder().fromJson("""{"version":8,"sources":{},"layers":[]}""")) {
                                val position = LatLng(40.0, 29.0)
                                map.addMarker(MarkerOptions().position(position))
                                map.setOnMarkerClickListener { taps++; true }
                                map.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 13.0))
                                readyView = view
                            }
                        }
                    }
                }
            }
        }
        compose.waitUntil(15000) { currentView != null && readyView === currentView }
        fun tap() = compose.onNodeWithTag("lifecycle-map").performTouchInput { click(center - Offset(0f, 12.dp.toPx())) }
        tap(); compose.waitUntil(5000) { taps == 1 }
        val old = currentView
        if (swapOwner) compose.runOnIdle { owner = secondOwner }
        else {
            compose.runOnIdle { visible = false }
            compose.onNodeWithTag("lifecycle-map").assertDoesNotExist()
            compose.runOnIdle { visible = true }
        }
        compose.waitUntil(15000) { currentView !== old && readyView === currentView }
        compose.runOnIdle {
            assertNotSame(old, currentView)
            if (swapOwner) assertEquals(0, firstOwner.registry.observerCount)
        }
        tap(); compose.waitUntil(5000) { taps == 2 }
        compose.runOnIdle { visible = false }
        compose.onNodeWithTag("lifecycle-map").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(0, firstOwner.registry.observerCount)
            assertEquals(0, secondOwner.registry.observerCount)
            firstOwner.registry.currentState = Lifecycle.State.DESTROYED
            secondOwner.registry.currentState = Lifecycle.State.DESTROYED
        }
    }
    @Test fun changingLifecycleOwnerCreatesNewUsableNativeMap() = verifyReentry(true)
    @Test fun navigationAwayAndBackCreatesNewUsableNativeMap() = verifyReentry(false)
}
