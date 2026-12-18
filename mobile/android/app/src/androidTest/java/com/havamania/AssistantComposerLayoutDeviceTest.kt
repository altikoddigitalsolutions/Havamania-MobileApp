package com.havamania

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AssistantComposerLayoutDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun content(scale: Float = 1f, body: @Composable () -> Unit) {
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.LIGHT)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors),
                LocalDensity provides Density(LocalDensity.current.density, scale)) { body() }
        }
    }
    @Test fun keyboardDoesNotInflateComposerOrHideConversation() {
        compose.activityRule.scenario.onActivity {
            it.enableEdgeToEdge()
            it.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
        var sent = ""
        content {
            var draft by remember { mutableStateOf("") }
            AssistantChatScaffold(bottomBar = {
                ChatInput(draft, { draft = it }, { sent = it }, false, HavamaniaTheme.colors, HavamaniaStyles(), onAttachPhoto = {})
            }) { padding ->
                Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).testTag("chat-viewport")) {
                    Text("Sohbet alanı")
                }
            }
        }
        val composer = compose.onNodeWithTag("assistant-input")
        val before = composer.getUnclippedBoundsInRoot().let { it.bottom - it.top }
        compose.onNode(hasSetTextAction()).performTouchInput { click() }
        val decor = compose.activity.window.decorView
        compose.waitUntil(8000) {
            compose.runOnUiThread { ViewCompat.getRootWindowInsets(decor)?.isVisible(WindowInsetsCompat.Type.ime()) == true }
        }
        compose.waitForIdle()
        compose.onNode(hasSetTextAction()).performTextReplacement("Kısa taslak")
        val bounds = composer.getUnclippedBoundsInRoot()
        assertTrue("Keyboard must not become composer height: $bounds, before=$before", (bounds.bottom - bounds.top) <= before + 4.dp)
        assertTrue("Conversation must retain usable height", compose.onNodeWithTag("chat-viewport").getUnclippedBoundsInRoot().let { it.bottom - it.top } > 72.dp)
        val imeTop = compose.runOnUiThread {
            (decor.height - (ViewCompat.getRootWindowInsets(decor)?.getInsets(WindowInsetsCompat.Type.ime())?.bottom ?: 0)) /
                compose.activity.resources.displayMetrics.density
        }
        assertTrue("Composer must sit above IME: $bounds imeTop=$imeTop", bounds.bottom.value <= imeTop + 4f)
        compose.onNodeWithContentDescription("Fotoğraf ekle").assertIsDisplayed()
        compose.onNodeWithContentDescription("Mesaj gönder").assertIsDisplayed().performTouchInput { click() }
        compose.runOnIdle { assertEquals("Kısa taslak", sent) }
    }
    @Test fun jumpUsesSeparateRowAndReturnsToLatest() {
        content {
            val state = rememberLazyListState()
            val messages = remember { List(30) { AltikodChatMessage(text = "Satır $it", isUser = false) } }
            FollowAssistantConversation(state, messages, false)
            Box(Modifier.width(320.dp).height(320.dp)) {
                AssistantConversationPane(state, messages.lastIndex) {
                    items(messages, key = { it.id }) { Text(it.text, Modifier.height(64.dp)) }
                }
            }
        }
        compose.onNodeWithTag("assistant-message-list").performScrollToIndex(1)
        val jump = compose.onNodeWithText("Son mesaja git").assertIsDisplayed()
        val listBottom = compose.onNodeWithTag("assistant-message-list").getUnclippedBoundsInRoot().bottom
        assertTrue("Jump must not overlay a message", jump.getUnclippedBoundsInRoot().top >= listBottom)
        jump.performClick()
        compose.onNodeWithText("Satır 29").assertIsDisplayed()
        jump.assertDoesNotExist()
    }
    @Test fun longDraftIsBoundedAndShrinksAtLargeFont() {
        val draft = mutableStateOf("")
        content(2f) {
            AssistantChatScaffold(bottomBar = {
                ChatInput(draft.value, { draft.value = it }, {}, false, HavamaniaTheme.colors, HavamaniaStyles())
            }) { padding -> Box(Modifier.padding(padding)) }
        }
        val composer = compose.onNodeWithTag("assistant-input")
        val empty = composer.getUnclippedBoundsInRoot().let { it.bottom - it.top }
        compose.runOnIdle { draft.value = "Bir satır\n".repeat(12) }
        val long = composer.getUnclippedBoundsInRoot().let { it.bottom - it.top }
        assertTrue(long > empty)
        compose.runOnIdle { draft.value = "Bir satır\n".repeat(24) }
        assertTrue("Draft must scroll internally after its line limit", composer.getUnclippedBoundsInRoot().let { it.bottom - it.top } <= long + 2.dp)
        compose.onNodeWithContentDescription("Mesaj gönder").assertIsDisplayed()
        compose.runOnIdle { draft.value = "" }
        assertTrue(composer.getUnclippedBoundsInRoot().let { it.bottom - it.top } <= empty + 2.dp)
    }
}
