package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class RouteMissingTripDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun fixture(missing: Boolean) {
        var retries = 0
        var returns = 0
        var settings = 0
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                RouteErrorState(if (missing) "Seyahat bulunamadı." else "Rota alınamadı.",
                    onRetry = { retries++ }, onOpenSettings = { settings++ }, onPickOrigin = { returns++ },
                    missingTrip = missing)
            }
        }
        if (missing) {
            compose.onNodeWithText("Seyahat bulunamadı.").assertIsDisplayed()
            compose.onNodeWithText("TEKRAR DENE").assertDoesNotExist()
            compose.onNodeWithText("KONUMU AÇ").assertDoesNotExist()
            compose.onNodeWithText("Seyahatlere dön").performClick()
            compose.runOnIdle { assertEquals(1, returns); assertEquals(0, retries); assertEquals(0, settings) }
        } else {
            compose.onNodeWithText("Seyahatlere dön").assertDoesNotExist()
            compose.onNodeWithText("TEKRAR DENE").performClick()
            compose.runOnIdle { assertEquals(0, returns); assertEquals(1, retries); assertEquals(0, settings) }
        }
    }
    @Test fun missingTripOffersReturnInsteadOfUselessRetryOrLocationSettings() = fixture(true)
    @Test fun temporaryRouteFailureKeepsRetryAction() = fixture(false)
}
