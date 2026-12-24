package com.havamania

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class RouteMapRecreationDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()
    private class Server : AutoCloseable {
        private val listener = ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"))
        val url = "http://127.0.0.1:${listener.localPort}/style.json"
        private val worker = thread(isDaemon = true, name = "rotation-map-http") {
            while (!listener.isClosed) {
                runCatching {
                    listener.accept().use { socket ->
                        socket.soTimeout = 5000
                        val reader = socket.getInputStream().bufferedReader()
                        while (!reader.readLine().isNullOrEmpty()) { }
                        val body = """{"version":8,"sources":{},"layers":[]}""".toByteArray()
                        socket.getOutputStream().apply {
                            write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nCache-Control: no-store\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray())
                            write(body); flush()
                        }
                    }
                }
            }
        }
        override fun close() { listener.close(); worker.join(2000) }
    }
    private fun fixture(rotate: Boolean) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        check(context.packageName == "com.havamania.qa.lifecycle")
        Server().use { server ->
            val intent = Intent(context, RouteMapRecreationTestActivity::class.java).putExtra("style_url", server.url)
            ActivityScenario.launch<RouteMapRecreationTestActivity>(intent).use { scenario ->
                fun awaitReady(expectedOrientation: Int? = null) {
                    compose.waitUntil(15000) {
                        var ready = false
                        scenario.onActivity { ready = it.ready && (expectedOrientation == null || it.resources.configuration.orientation == expectedOrientation) }
                        ready
                    }
                }
                fun tap(expected: Int) {
                    compose.onNodeWithTag("recreated-map").performTouchInput { click(center - Offset(0f, 12.dp.toPx())) }
                    compose.waitUntil(5000) { compose.onAllNodesWithText("Dokunma: $expected").fetchSemanticsNodes().isNotEmpty() }
                }
                if (rotate) scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
                awaitReady(if (rotate) Configuration.ORIENTATION_PORTRAIT else null)
                tap(1)
                val directions: List<Int?> = if (rotate) listOf(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) else listOf(null)
                var count = 1
                for (direction in directions) {
                    lateinit var old: RouteMapRecreationTestActivity
                    scenario.onActivity { old = it }
                    val oldMap = old.currentMap
                    if (direction == null) scenario.recreate()
                    else scenario.onActivity { it.requestedOrientation = direction }
                    val orientation = direction?.let { if (it == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT }
                    compose.waitUntil(15000) {
                        var replaced = false
                        scenario.onActivity { replaced = it !== old }
                        replaced
                    }
                    awaitReady(orientation)
                    scenario.onActivity { assertNotSame(old, it); assertNotSame(oldMap, it.currentMap) }
                    assertTrue(old.isDestroyed)
                    compose.onNodeWithText("Dokunma: $count").assertExists()
                    tap(++count)
                }
            }
        }
    }
    @Test fun actualActivityRecreationCreatesUsableMapAndKeepsSavedState() = fixture(false)
    @Test fun portraitLandscapePortraitCreatesUsableMapsAndKeepsSavedState() = fixture(true)
}
