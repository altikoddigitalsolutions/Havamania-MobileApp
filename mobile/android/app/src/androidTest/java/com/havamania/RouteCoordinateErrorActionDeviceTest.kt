package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class RouteCoordinateErrorActionDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Test fun invalidTripCoordinatesOfferTripListInsteadOfGpsSettings() {
        var trips = 0
        var gps = 0
        var retries = 0
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                RouteErrorState("Hedef konumunu arama önerilerinden seçin.", onRetry = { retries++ },
                    onOpenSettings = { gps++ }, onEditTrip = { trips++ })
            }
        }
        compose.onNodeWithText("KONUMU AÇ").assertDoesNotExist()
        compose.onNodeWithText("TEKRAR DENE").assertDoesNotExist()
        compose.onNodeWithText("Seyahatlere dön").performClick()
        compose.runOnIdle { assertEquals(1, trips); assertEquals(0, gps); assertEquals(0, retries) }
    }
}
