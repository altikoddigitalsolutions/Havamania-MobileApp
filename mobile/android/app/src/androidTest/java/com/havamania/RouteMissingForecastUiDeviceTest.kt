package com.havamania

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.havamania.ui.theme.*
import java.time.Instant
import java.time.ZoneId
import org.junit.Rule
import org.junit.Test

class RouteMissingForecastUiDeviceTest {
    @get:Rule val compose = createComposeRule()
    private fun content(theme: AppTheme, child: @Composable () -> Unit) {
        compose.setContent {
            val colors = ThemeFactory.createColors(theme)
            val density = LocalDensity.current
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors),
                LocalDensity provides Density(density.density, 1.6f)) {
                ProvideResponsiveLayout { MaterialTheme { child() } }
            }
        }
    }
    @Test fun missingForecastStopStillOpensDetailsWithHonestTimeAndNoInventedWeather() {
        var selected by mutableStateOf(false)
        val point = RouteWaypoint(GeoPoint(40.0, 29.0), 1000.0, placeName = "Ara durak")
        content(AppTheme.LIGHT) {
            Column(Modifier.width(320.dp).height(650.dp)) {
                if (selected) RouteWaypointDetailCard(point, true) { selected = false }
                else TimelineWaypointItem("Ara durak", "Saat bilinmiyor", null,
                    missingForecastLabel = "Tahmin alınamadı", etaEpochMillis = null) { selected = true }
            }
        }
        compose.onNodeWithText("Ara durak").performClick()
        compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").assertIsDisplayed()
        compose.onNodeWithText("Tahmini geçiş (çıkış saati): Saat bilinmiyor").assertExists()
        compose.onNodeWithText("Tahmin alınamadı").assertIsDisplayed()
        compose.onNodeWithText("Güneşli").assertDoesNotExist()
        compose.onNodeWithText("Sıcaklık:", substring = true).assertDoesNotExist()
        compose.onNodeWithContentDescription("Güzergâh ayrıntısını kapat").performClick()
        compose.onNodeWithText("Ara durak").assertIsDisplayed()
    }
    @Test fun beforeAnalysisMissingForecastIsNotReportedAsFailedRequest() {
        content(AppTheme.DARK) {
            RouteWaypointDetailCard(RouteWaypoint(GeoPoint(40.0, 29.0), 1000.0), false) {}
        }
        compose.onNodeWithText("Analiz tamamlanmadı").assertIsDisplayed()
        compose.onNodeWithText("Tahmin alınamadı").assertDoesNotExist()
        compose.onNodeWithText("Sıcaklık:", substring = true).assertDoesNotExist()
    }
    @Test fun partialAnalysisWarningRemainsVisibleWithLargeFont() {
        val now = Instant.now()
        val departure = now.plusSeconds(3600).atZone(ZoneId.of("Europe/Istanbul"))
        val trip = TravelPlan(city = "Ankara", startDate = departure.toLocalDate(), endDate = departure.toLocalDate(),
            departureTime = departure.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")))
        val clock = routeNotificationClock(trip, "Europe/Istanbul", now)!!
        content(AppTheme.DARK) {
            CompositionLocalProvider(LocalRouteDepartureState provides RouteDepartureUiState(clock = clock)) {
                Column(Modifier.width(320.dp).height(650.dp).verticalScroll(rememberScrollState())) {
                    RouteContent(trip, RouteResult.Success(RoutePath(emptyList(), 1000.0, 600.0)), emptyList(), null, null,
                        clock.departure.toEpochMilli(), false, true, true, null,
                        onRetryRoute = {}, onAnalyze = {}, onSelect = {})
                }
            }
        }
        compose.onNodeWithText("Bazı güzergâh noktalarında hava verisi eksik. Bu kesimlerde tüm hava riskleri değerlendirilemedi.")
            .performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText("Tahmin alınamadı").assertCountEquals(2)
    }
}
