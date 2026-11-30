package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AssistantChatSavePromptDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun restoredConfirmationIsBoundToBothOwnerAndConversation() {
        val restoration = StateRestorationTester(compose)
        var owner = "A"
        var conversation = "first"
        val saves = mutableListOf<String>()
        restoration.setContent {
            val activeOwner = owner
            val activeConversation = conversation
            var requested by rememberOwnerFlag(activeOwner, "saveChat:$activeConversation")
            val c = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides c,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(c)) {
                Column {
                    Button(onClick = { requested = true }) { Text("Kaydet penceresini aç") }
                    AssistantChatSavePrompt(requested, ProfileSaveState.Idle, false, true, false,
                        onDismiss = { requested = false },
                        onConfirm = { saves.add("$activeOwner:$activeConversation"); requested = false })
                }
            }
        }
        compose.onNodeWithText("Kaydet penceresini aç").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Sohbeti kaydet?").assertIsDisplayed()
        compose.runOnIdle { conversation = "second"; assertTrue(saves.isEmpty()) }
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Sohbeti kaydet?").assertDoesNotExist()
        compose.onNodeWithText("Kaydet penceresini aç").performClick()
        compose.runOnIdle { owner = "B" }
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Sohbeti kaydet?").assertDoesNotExist()
        compose.onNodeWithText("Kaydet penceresini aç").performClick()
        compose.onNodeWithText("Vazgeç").performClick()
        compose.runOnIdle { assertTrue(saves.isEmpty()) }
        compose.onNodeWithText("Kaydet penceresini aç").performClick()
        compose.onNodeWithText("Kaydet ve bitir").performClick()
        compose.runOnIdle { assertEquals(listOf("B:second"), saves) }
    }

    @Test fun emptyOrLoadingHistoryCannotBeSavedAndPendingSaveLocksButtons() {
        val requested = mutableStateOf(true)
        val messages = mutableStateOf(false)
        val unavailable = mutableStateOf(false)
        val sending = mutableStateOf(false)
        val state = mutableStateOf<ProfileSaveState>(ProfileSaveState.Idle)
        var saves = 0
        compose.setContent {
            val c = ThemeFactory.createColors(AppTheme.LIGHT)
            CompositionLocalProvider(LocalHavamaniaColors provides c,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(c)) {
                AssistantChatSavePrompt(requested.value, state.value, sending.value, messages.value,
                    unavailable.value, onDismiss = { requested.value = false }, onConfirm = { saves++ })
            }
        }
        compose.onNodeWithText("Sohbeti kaydet?").assertDoesNotExist()
        compose.runOnIdle { messages.value = true; unavailable.value = true }
        compose.onNodeWithText("Sohbeti kaydet?").assertDoesNotExist()
        compose.runOnIdle { unavailable.value = false; sending.value = true }
        compose.onNodeWithText("Kaydet ve bitir").assertIsNotEnabled()
        compose.runOnIdle { sending.value = false }
        compose.onNodeWithText("Kaydet ve bitir").performClick()
        compose.runOnIdle { assertEquals(1, saves); state.value = ProfileSaveState.Saving }
        compose.onNodeWithText("Kaydet ve bitir").assertIsNotEnabled()
        compose.onNodeWithText("Vazgeç").assertIsNotEnabled()
        compose.runOnIdle { state.value = ProfileSaveState.Failed("Deneme hatası") }
        compose.onNodeWithText("Tekrar dene").performClick()
        compose.runOnIdle { assertEquals(2, saves) }
        compose.onNodeWithText("Vazgeç").performClick()
        compose.onNodeWithText("Sohbeti kaydet?").assertDoesNotExist()
    }
}
