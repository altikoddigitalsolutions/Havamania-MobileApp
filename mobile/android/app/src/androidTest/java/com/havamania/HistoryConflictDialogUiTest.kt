package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.havamania.ui.theme.*
import java.io.File
import android.graphics.Bitmap
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class HistoryConflictDialogUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val local = AiHistoryEntity(id = "review", userId = "A", title = "Yerel başlık", summary = "Yerel özet",
        updatedAt = 200, pendingUpload = true, messages = listOf(AltikodChatMessage(id = "one", text = "Yerel mesaj", isUser = true)))
    private val remote = local.copy(title = "Sunucu başlık", summary = "Sunucu özet", updatedAt = 150,
        messages = listOf(AltikodChatMessage(id = "two", text = "Sunucu mesaj")))
    private fun content(state: State<HistoryConflictState>, owner: String = "A", choose: (HistoryConflictChoice) -> Unit,
        refresh: (String) -> Unit = {}, close: () -> Unit = {}, theme: AppTheme = AppTheme.DARK, fontScale: Float = 1f) {
        compose.setContent {
            val colors = ThemeFactory.createColors(theme)
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale), LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                HistoryConflictDialog(state.value, owner, choose, refresh, close)
            }
        }
    }
    private fun screenshot(name: String) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()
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
    @Test fun compareRequiresSelectionAndConfirmationAndShowsBothSources() {
        val review = HistoryConflictReview(local, remote)
        val state = mutableStateOf<HistoryConflictState>(HistoryConflictState.Ready(review))
        var chosen: HistoryConflictChoice? = null
        content(state, choose = { chosen = it; state.value = HistoryConflictState.Applying(review) })
        compose.onNodeWithText("Yerel başlık").assertIsDisplayed()
        compose.onNodeWithText("Seçimi uygula").assertIsNotEnabled()
        assertNull(chosen)
        compose.onNodeWithTag("history-conflict-versions").performScrollToNode(hasText("Mesajları göster"))
        compose.onNodeWithText("Mesajları göster").performClick()
        compose.onNodeWithTag("history-conflict-versions").performScrollToNode(hasText("Yerel mesaj"))
        compose.onNodeWithText("Yerel mesaj").assertIsDisplayed()
        compose.onNodeWithTag("history-conflict-versions").performScrollToNode(hasText("Sunucu mesaj"))
        compose.onNodeWithText("Sunucu mesaj").assertIsDisplayed()
        compose.onNodeWithTag("history-conflict-versions").performScrollToNode(hasText("Sunucu"))
        compose.onNodeWithText("Sunucu").performClick()
        assertNull(chosen)
        compose.onNodeWithText("Seçimi uygula").assertIsEnabled()
        screenshot("history-conflict-review.png")
        compose.onNodeWithText("Seçimi uygula").performClick()
        compose.runOnIdle { assertEquals(HistoryConflictChoice.CLOUD, chosen) }
        compose.onNodeWithText("Uygulanıyor…").assertIsNotEnabled()
        compose.onNodeWithText("Vazgeç").assertIsNotEnabled()
    }
    @Test fun missingCloudKeepsLocalAndDismissDoesNotApplyAnything() {
        val state = mutableStateOf<HistoryConflictState>(HistoryConflictState.Ready(HistoryConflictReview(local, null)))
        var chosen = false; var closed = false
        content(state, choose = { chosen = true }, close = { closed = true })
        compose.onNodeWithText("Seçimi uygula").assertIsNotEnabled()
        compose.onNodeWithText("Vazgeç").performClick()
        compose.runOnIdle { assertTrue(closed); assertFalse(chosen) }
    }
    @Test fun failedReviewOffersRefreshAndForeignOwnerCannotSeeComparison() {
        val state = mutableStateOf<HistoryConflictState>(HistoryConflictState.Failed("A", "review", "Sürümleri yenile"))
        var refreshed: String? = null
        content(state, choose = {}, refresh = { refreshed = it })
        compose.onNodeWithText("Yenile").performClick()
        compose.runOnIdle { assertEquals("review", refreshed); state.value = HistoryConflictState.Ready(
            HistoryConflictReview(local.copy(userId = "B"), remote.copy(userId = "B"))) }
        compose.onNodeWithText("Sohbet sürümlerini karşılaştır").assertDoesNotExist()
    }
    @Test fun lightThemeAndLargeFontKeepSelectionAndConfirmationReachable() {
        val state = mutableStateOf<HistoryConflictState>(HistoryConflictState.Ready(HistoryConflictReview(local, remote)))
        var chosen: HistoryConflictChoice? = null
        content(state, choose = { chosen = it }, theme = AppTheme.LIGHT, fontScale = 1.5f)
        compose.onNodeWithTag("history-conflict-versions").performScrollToNode(hasText("Sunucu"))
        compose.onNodeWithText("Sunucu").performClick()
        compose.onNodeWithText("Seçimi uygula").assertIsDisplayed().assertIsEnabled()
        screenshot("history-conflict-review-light.png")
        compose.onNodeWithText("Seçimi uygula").performClick()
        compose.runOnIdle { assertEquals(HistoryConflictChoice.CLOUD, chosen) }
    }

    @Test fun deviceSelectionRequiresSeparateFinalConfirmation() {
        val state = mutableStateOf<HistoryConflictState>(HistoryConflictState.Ready(HistoryConflictReview(local, remote)))
        var chosen: HistoryConflictChoice? = null
        content(state, choose = { chosen = it })
        compose.onNodeWithText("Bu cihaz").performClick()
        assertNull(chosen)
        compose.onNodeWithText("Seçimi uygula").performClick()
        compose.runOnIdle { assertEquals(HistoryConflictChoice.DEVICE, chosen) }
    }

    @Test fun leavingComparisonCancelsTheReviewWithoutChoosingAVersion() {
        val state = mutableStateOf<HistoryConflictState>(HistoryConflictState.Ready(HistoryConflictReview(local, remote)))
        var chosen = false; var closed = false
        content(state, choose = { chosen = true }, close = { closed = true })
        compose.runOnIdle { state.value = HistoryConflictState.Closed }
        compose.waitForIdle()
        compose.runOnIdle { assertTrue(closed); assertFalse(chosen) }
    }

    @Test fun checkingOutcomeDisablesReplayAndShowsOnlyVerificationProgress() {
        val state = mutableStateOf<HistoryConflictState>(HistoryConflictState.Checking(HistoryConflictReview(local, remote)))
        var chosen = false
        content(state, choose = { chosen = true })
        compose.onNodeWithText("Doğrulanıyor…").assertIsDisplayed().assertIsNotEnabled()
        compose.onNodeWithText("Vazgeç").assertIsNotEnabled()
        compose.runOnIdle { assertFalse(chosen); state.value = HistoryConflictState.Failed("A", "review", "Seçimin sonucu doğrulanamadı.") }
        compose.onNodeWithText("Yenile").assertIsEnabled()
        compose.onNodeWithText("Seçimin sonucu doğrulanamadı.").assertIsDisplayed()
    }

}
