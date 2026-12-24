package com.havamania

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createComposeRule
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.maps.MapLibreMap

class RouteMapStyleCallbackDeviceTest {
    @get:Rule val compose = createComposeRule()
    private class Server : AutoCloseable {
        private val listener = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        val requested = AtomicBoolean()
        val release = CountDownLatch(1)
        val url = "http://127.0.0.1:${listener.localPort}/style.json"
        private val worker = thread(isDaemon = true, name = "map-style-local-http") {
            runCatching {
                listener.accept().use { socket ->
                    socket.soTimeout = 5000
                    val reader = socket.getInputStream().bufferedReader()
                    while (!reader.readLine().isNullOrEmpty()) { }
                    requested.set(true)
                    check(release.await(20, TimeUnit.SECONDS))
                    val body = """{"version":8,"sources":{},"layers":[]}""".toByteArray()
                    socket.getOutputStream().apply {
                        write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray())
                        write(body); flush()
                    }
                }
            }
        }
        override fun close() { release.countDown(); listener.close(); worker.join(2000) }
    }
    @Test fun disposedBindingIgnoresStyleThatActuallyFinishesLater() {
        Server().use { server ->
            var binding by mutableStateOf(true)
            var map: MapLibreMap? = null
            var completed = false
            var readyCalls = 0
            compose.setContent {
                MapLibre.getInstance(LocalContext.current, null, WellKnownTileServer.MapLibre)
                val view = rememberMapViewWithLifecycle()
                RouteMapSurface(view, Modifier.size(300.dp))
                LaunchedEffect(view) { view.getMapAsync { map = it } }
                if (binding) BindRouteMapStyle(view, server.url) { _, _ -> readyCalls++ }
            }
            compose.waitUntil(15000) { server.requested.get() && map != null }
            compose.runOnIdle { binding = false }
            compose.runOnIdle { requireNotNull(map).getStyle { completed = true } }
            assertFalse(completed)
            server.release.countDown()
            compose.waitUntil(10000) { completed }
            compose.runOnIdle { assertEquals(0, readyCalls) }
        }
    }
    @Test fun pendingStyleUsesLatestCallbackWithoutRestartingMapLoad() {
        Server().use { server ->
            var receiver by mutableStateOf("old")
            val delivered = mutableListOf<String>()
            compose.setContent {
                MapLibre.getInstance(LocalContext.current, null, WellKnownTileServer.MapLibre)
                val view = rememberMapViewWithLifecycle()
                RouteMapSurface(view, Modifier.size(300.dp))
                val label = receiver
                BindRouteMapStyle(view, server.url) { _, _ -> delivered += label }
            }
            compose.waitUntil(15000) { server.requested.get() }
            compose.runOnIdle { receiver = "new" }
            server.release.countDown()
            compose.waitUntil(10000) { delivered.isNotEmpty() }
            compose.runOnIdle { assertEquals(listOf("new"), delivered) }
        }
    }
}
