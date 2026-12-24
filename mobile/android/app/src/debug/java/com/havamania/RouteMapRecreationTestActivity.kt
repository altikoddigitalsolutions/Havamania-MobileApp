package com.havamania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView

/** Isolated debug host for real Activity recreation of the production map binding. */
class RouteMapRecreationTestActivity : ComponentActivity() {
    @Volatile var currentMap: MapView? = null
    @Volatile var ready = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        check(packageName == "com.havamania.qa.lifecycle")
        val styleUrl = checkNotNull(intent.getStringExtra("style_url"))
        check(styleUrl.startsWith("http://127.0.0.1:"))
        MapLibre.getInstance(this, null, WellKnownTileServer.MapLibre)
        setContent {
            var clicks by rememberSaveable { mutableIntStateOf(0) }
            val view = rememberMapViewWithLifecycle()
            currentMap = view
            Column {
                Text("Dokunma: $clicks")
                RouteMapSurface(view, Modifier.size(300.dp).testTag("recreated-map"))
            }
            BindRouteMapStyle(view, styleUrl) { map, _ ->
                val point = LatLng(40.0, 29.0)
                map.addMarker(MarkerOptions().position(point))
                map.setOnMarkerClickListener { clicks++; true }
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(point, 13.0))
                ready = true
            }
        }
    }
}
