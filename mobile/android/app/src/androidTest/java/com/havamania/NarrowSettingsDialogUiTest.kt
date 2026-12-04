package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Synthetic callbacks only; never invokes account deletion or real preferences. */
class NarrowSettingsDialogUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var hideKeyboard: () -> Unit = {}
    private fun content(theme: AppTheme = AppTheme.DARK, body: @Composable () -> Unit) {
        compose.setContent {
            val keyboard = LocalSoftwareKeyboardController.current
            SideEffect { hideKeyboard = { keyboard?.hide() } }
            val colors = ThemeFactory.createColors(theme)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) { body() }
        }
    }
    @Test fun everyThemeIncludingAutomaticCanBeReachedAndSelected() {
        val selected = mutableStateOf(AppTheme.AUTO)
        var closed = false
        content { ThemeSelectionDialog(selected.value, { selected.value = it }, { closed = true }) }
        for (theme in AppTheme.entries) {
            compose.onNodeWithText(theme.title).performScrollTo().assertIsDisplayed().performClick()
            compose.onNodeWithText(theme.title).assertIsSelected()
            compose.runOnIdle { assertEquals(theme, selected.value) }
        }
        compose.onNodeWithText("Kapat").assertIsDisplayed().performClick()
        compose.runOnIdle { assertTrue(closed) }
    }
    @Test fun allTonesRemainSelectableAndCloseStaysVisible() {
        val selected = mutableStateOf(AssistantTone.SAMIMI)
        content(AppTheme.LIGHT) { ToneSelectionDialog(selected.value, { selected.value = it }, {}) }
        for (tone in AssistantTone.entries) {
            compose.onNodeWithText(tone.title).performScrollTo().assertIsDisplayed().performClick()
            compose.onNodeWithText(tone.title).assertIsSelected()
            compose.runOnIdle { assertEquals(tone, selected.value) }
        }
        compose.onNodeWithText("Kapat").assertIsDisplayed().performClick()
    }
    @Test fun accountErrorAndFieldsCanBeScrolledWithoutHidingConfirmationActions() {
        var received: String? = null
        content { AccountDeleteDialog({}, { received = it }, error = "Bağlantı kurulamadı. ".repeat(8)) }
        compose.onNodeWithText("HESABI SİL").assertIsNotEnabled()
        compose.onNodeWithTag("account-delete-password").performScrollTo().performTextInput("test-only-password")
        compose.onNodeWithTag("account-delete-confirmation").performScrollTo().performTextInput("SİL")
        compose.runOnIdle { hideKeyboard() }
        compose.onNodeWithText("HESABI SİL").assertIsDisplayed().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals("test-only-password", received) }
        compose.onNodeWithText("Vazgeç").assertIsDisplayed().assertIsEnabled()
    }
    @Test fun busyDeletionDisablesBothFieldsAndActionsThenAllowsRetry() {
        val busy = mutableStateOf(false)
        var calls = 0
        content(AppTheme.LIGHT) { AccountDeleteDialog({}, { calls++ }, busy = busy.value) }
        compose.onNodeWithTag("account-delete-password").performScrollTo().performTextInput("test-only-password")
        compose.onNodeWithTag("account-delete-confirmation").performScrollTo().performTextInput("SİL")
        compose.runOnIdle { hideKeyboard() }
        compose.runOnIdle { busy.value = true }
        compose.onNodeWithTag("account-delete-password").assertIsNotEnabled()
        compose.onNodeWithTag("account-delete-confirmation").assertIsNotEnabled()
        compose.onNodeWithText("HESABI SİL").assertIsNotEnabled().performClick()
        compose.onNodeWithText("Vazgeç").assertIsNotEnabled().performClick()
        compose.runOnIdle { assertEquals(0, calls); busy.value = false }
        compose.onNodeWithText("HESABI SİL").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, calls) }
    }
}
