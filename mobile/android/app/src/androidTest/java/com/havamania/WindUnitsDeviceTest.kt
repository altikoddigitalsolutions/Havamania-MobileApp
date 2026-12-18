package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.platform.app.InstrumentationRegistry
import com.havamania.ui.theme.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class WindUnitsDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Test fun allWindUnitsAreReachableAndSelectionDismissesDialog() {
        val selected = mutableStateOf(WindSpeedUnit.KMH)
        val visible = mutableStateOf(true)
        compose.setContent {
            if (visible.value) WindUnitSelectionDialog(selected.value,
                { selected.value = it }, { visible.value = false })
        }
        for (unit in WindSpeedUnit.entries) {
            compose.runOnIdle { visible.value = true }
            compose.onNodeWithText("${unit.title} (${unit.symbol})").performScrollTo().assertIsDisplayed().performClick()
            compose.runOnIdle { assertEquals(unit, selected.value); assertFalse(visible.value) }
        }
    }
    @Test fun mainMetricAndGustReactToSelectionWithoutReplacingWeather() {
        val unit = mutableStateOf(WindSpeedUnit.KMH)
        val data = WeatherData(windSpeed = 18.52, windGust = 37.04)
        val gust = WeatherDetailData("Rüzgar Hamlesi", "37 km/sa", "Maksimum hız")
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors), LocalWindUnit provides unit.value) {
                Column {
                    Text(weatherHeroMetrics(data, LocalWindUnit.current).wind)
                    WeatherDetailCard(gust.copy(value = weatherDetailWindValue(data, gust, LocalWindUnit.current)))
                }
            }
        }
        compose.onNodeWithText("19 km/sa").assertIsDisplayed()
        compose.runOnIdle { unit.value = WindSpeedUnit.KNOT }
        compose.onNodeWithText("10 kn").assertIsDisplayed()
        compose.onNodeWithText("20 kn").assertIsDisplayed()
        compose.runOnIdle { unit.value = WindSpeedUnit.MS }
        compose.onNodeWithText("5 m/s").assertIsDisplayed()
        compose.onNodeWithText("10 m/s").assertIsDisplayed()
    }
    @Test fun preferencePersistsAndIsIsolatedBetweenOwners() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val first = "wind-qa-${UUID.randomUUID()}"
        val second = "wind-qa-${UUID.randomUUID()}"
        try {
            ThemeManager.saveWindUnit(context, WindSpeedUnit.KNOT, first)
            assertEquals(WindSpeedUnit.KNOT, ThemeManager.getWindUnit(context, first).first())
            assertEquals(WindSpeedUnit.KMH, ThemeManager.getWindUnit(context, second).first())
            ThemeManager.saveWindUnit(context, WindSpeedUnit.MPH, second)
            assertEquals(WindSpeedUnit.KNOT, ThemeManager.getWindUnit(context, first).first())
        } finally {
            context.dataStore.edit {
                it.remove(stringPreferencesKey("havamania:$first:wind_unit"))
                it.remove(stringPreferencesKey("havamania:$second:wind_unit"))
            }
        }
    }
}
