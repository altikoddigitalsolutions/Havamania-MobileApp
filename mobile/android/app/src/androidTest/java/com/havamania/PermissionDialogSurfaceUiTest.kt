package com.havamania

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PermissionDialogSurfaceUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun verify(notification: Boolean) {
        val theme = mutableStateOf(AppTheme.LIGHT)
        var confirms = 0
        var dismisses = 0
        compose.setContent {
            val colors = ThemeFactory.createColors(theme.value)
            val short = Configuration(LocalConfiguration.current).apply { screenHeightDp = 300 }
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors),
                LocalConfiguration provides short) {
                if (notification) NotificationPermissionRationale({ confirms++ }, { dismisses++ })
                else LocationPermissionRationale({ confirms++ }, { dismisses++ })
            }
        }
        AppTheme.values().filter { it != AppTheme.AUTO }.forEachIndexed { index, palette ->
            compose.runOnIdle { theme.value = palette }
            compose.onNodeWithText(if (notification) "BİLDİRİMLERİ AÇ" else "KONUMU PAYLAŞ")
                .performScrollTo().assertIsDisplayed().performClick()
            compose.onNodeWithText("Daha sonra").performScrollTo().assertIsDisplayed().performClick()
            compose.runOnIdle { assertEquals(index + 1, confirms); assertEquals(index + 1, dismisses) }
        }
    }
    @Test fun locationActionsRemainReachableAcrossPalettesInShortViewport() = verify(false)
    @Test fun notificationActionsRemainReachableAcrossPalettesInShortViewport() = verify(true)
}
