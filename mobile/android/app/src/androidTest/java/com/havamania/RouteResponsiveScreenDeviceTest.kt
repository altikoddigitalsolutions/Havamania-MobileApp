package com.havamania

import android.app.Application
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.havamania.ui.theme.*
import java.net.InetAddress
import java.net.ServerSocket
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.concurrent.thread
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer

class RouteResponsiveScreenDeviceTest {
    @get:Rule val compose = createComposeRule()
    private class Server : AutoCloseable {
        private val listener = ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"))
        val url = "http://127.0.0.1:${listener.localPort}/style.json"
        private val worker = thread(isDaemon = true, name = "route-screen-style-http") {
            while (!listener.isClosed) runCatching {
                listener.accept().use { socket ->
                    socket.soTimeout = 5000
                    val reader = socket.getInputStream().bufferedReader()
                    while (!reader.readLine().isNullOrEmpty()) { }
                    val body = """{"version":8,"sources":{},"layers":[]}""".toByteArray()
                    socket.getOutputStream().apply {
                        write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray())
                        write(body); flush()
                    }
                }
            }
        }
        override fun close() { listener.close(); worker.join(2000) }
    }
    @Test fun fullRouteScreenKeepsSelectedStopAcrossPhoneAndTabletLayouts() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        val departure = LocalDateTime.now(ZoneOffset.UTC).plusHours(2)
        val plan = TravelPlan(id = "responsive-route", city = "Ankara", latitude = 39.9, longitude = 32.8,
            originCity = "İstanbul", originLatitude = 41.0, originLongitude = 29.0,
            startDate = departure.toLocalDate(), endDate = departure.toLocalDate().plusDays(1),
            departureTime = departure.format(DateTimeFormatter.ofPattern("HH:mm")))
        val source = MutableStateFlow<TravelPlan?>(plan)
        var noRoute = false
        var routeCalls = 0
        var openTrips = 0
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult {
                routeCalls++
                return if (noRoute) RouteResult.NoRoute else
                    RouteResult.Success(RoutePath(listOf(origin, GeoPoint(40.5, 30.0), destination), 300000.0, 7200.0))
            }
        }
        val services = object : RouteAnalysisServices {
            override suspend fun timezone(point: GeoPoint) = "UTC"
            override suspend fun weatherAtBatch(points: List<GeoPoint>, etas: List<Long?>): List<WaypointWeather?> = points.map { null }
            override suspend fun placeName(point: GeoPoint): String? = null
        }
        val store = ViewModelStore()
        lateinit var model: TravelRouteViewModel
        var modelJob: Job? = null
        compose.runOnIdle {
            model = TravelRouteViewModel(app, tripSource = { _, _ -> source }, routeProvider = provider, analysisServices = services)
            store.put("route", model); modelJob = model.viewModelScope.coroutineContext[Job]
        }
        try {
            Server().use { server ->
                var tablet by mutableStateOf(false)
                compose.setContent {
                    val configuration = Configuration(LocalConfiguration.current).apply {
                        orientation = if (tablet) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
                        screenWidthDp = if (tablet) 800 else 390
                        screenHeightDp = if (tablet) 600 else 750
                    }
                    val colors = ThemeFactory.createColors(AppTheme.DARK)
                    MapLibre.getInstance(LocalContext.current, null, WellKnownTileServer.MapLibre)
                    CompositionLocalProvider(LocalConfiguration provides configuration, LocalRouteMapStyleUrl provides server.url,
                        LocalHavamaniaColors provides colors, LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                        ProvideResponsiveLayout { MaterialTheme {
                            Box(Modifier.size(if (tablet) 800.dp else 390.dp, if (tablet) 600.dp else 750.dp)) {
                                TravelRouteWeatherScreen(plan.id, {}, model, onOpenTrips = { openTrips++ })
                            }
                        } }
                    }
                }
                compose.waitUntil(15000) { model.routeState.value is RouteResult.Success && model.departureMillis.value != null }
                compose.onAllNodesWithContentDescription("Güzergâh haritası").assertCountEquals(1)
                compose.onAllNodesWithText("Ara Nokta").onFirst().performScrollTo().performClick()
                compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertIsDisplayed()
                for (wide in listOf(true, false)) {
                    compose.runOnIdle { tablet = wide }
                    compose.onAllNodesWithContentDescription("Güzergâh haritası").assertCountEquals(1)
                    compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertIsDisplayed()
                }
                compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").performClick()
                compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertDoesNotExist()
                compose.runOnIdle { noRoute = true; model.loadTrip(plan.id) }
                compose.waitUntil(10000) { model.routeState.value is RouteResult.NoRoute }
                for (wide in listOf(false, true)) {
                    compose.runOnIdle { tablet = wide }
                    compose.onNodeWithText("Bu noktalar arasında sürüş rotası bulunamadı.").assertExists()
                    compose.onNodeWithText("Harita verisi şu an yüklenemedi").assertDoesNotExist()
                }
                val beforeRetry = routeCalls
                compose.runOnIdle { noRoute = false }
                compose.onNodeWithText("Rotayı tekrar yükle").performScrollTo().performClick()
                compose.waitUntil(10000) { model.routeState.value is RouteResult.Success && model.departureMillis.value != null }
                assertEquals(beforeRetry + 1, routeCalls)
                compose.onNodeWithText("Bu noktalar arasında sürüş rotası bulunamadı.").assertDoesNotExist()
                compose.runOnIdle { source.value = null }
                compose.waitUntil(10000) { model.tripMissing.value && model.trip.value == null }
                compose.onNodeWithText("Bu seyahat artık kullanılamıyor. Seyahat listenden başka bir kayıt seçebilirsin.").assertExists()
                compose.onNodeWithText("Seyahatlere dön").performScrollTo().performClick()
                assertEquals(1, openTrips)
            }
        } finally { compose.runOnIdle { store.clear() }; withTimeout(10000) { modelJob?.join() } }
    }
}
