package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class HistoryDeletionNoticeUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Test fun backgroundConfirmationRemovesErrorAndRetryButtonWithoutAnExtraTap() {
        val tracker = HistoryDeletionCompletionTracker { "A" }
        tracker.begin("A", "record", true)
        val error = mutableStateOf<String?>("Silme tamamlanamadı")
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                AiHistoryNoticePanel { AiHistoryDeletionNotice(false, error.value, {}) }
            }
        }
        compose.onNodeWithText("Silme tamamlanamadı").assertIsDisplayed()
        compose.onNodeWithText("Tekrar dene").assertIsDisplayed()
        compose.runOnIdle { runBlocking { tracker.reconcile("A", { false }, { true }, { error.value = null }) } }
        compose.onNodeWithText("Silme tamamlanamadı").assertDoesNotExist()
        compose.onNodeWithText("Tekrar dene").assertDoesNotExist()
    }
}
