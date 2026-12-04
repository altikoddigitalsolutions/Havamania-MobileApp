package com.havamania

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.havamania.ui.theme.*
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DialogActionContrastUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun actionsStayOperableAndBusyActionsStayDisabledInEveryPalette() {
        val theme = mutableStateOf(AppTheme.DARK)
        val enabled = mutableStateOf(true)
        var confirms = 0
        var dismisses = 0
        compose.setContent {
            val colors = ThemeFactory.createColors(theme.value)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                HavamaniaDialog(title = "Sohbeti sil", text = "Bu işlem geri alınamaz.",
                    confirmText = "Sil", onConfirm = { confirms++ }, dismissText = "Vazgeç",
                    onDismissRequest = { dismisses++ }, confirmColor = colors.error,
                    confirmEnabled = enabled.value, dismissEnabled = enabled.value)
            }
        }
        val themes = AppTheme.values().filter { it != AppTheme.AUTO }
        themes.forEachIndexed { index, palette ->
            compose.runOnIdle { theme.value = palette; enabled.value = true }
            compose.onNodeWithText("Vazgeç").assertIsDisplayed().assertIsEnabled().performClick()
            compose.onNodeWithText("Sil").assertIsDisplayed().assertIsEnabled().performClick()
            compose.runOnIdle { assertEquals(index + 1, confirms); assertEquals(index + 1, dismisses) }
            screenshot("dialog-actions-${palette.name.lowercase()}.png")
            compose.runOnIdle { enabled.value = false }
            compose.onNodeWithText("Vazgeç").assertIsNotEnabled().performClick()
            compose.onNodeWithText("Sil").assertIsNotEnabled().performClick()
            compose.runOnIdle { assertEquals(index + 1, confirms); assertEquals(index + 1, dismisses) }
        }
    }

    private fun screenshot(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("Screenshot unavailable")
        try {
            File(instrumentation.targetContext.getExternalFilesDir(null), name).outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally { bitmap.recycle() }
    }
}
