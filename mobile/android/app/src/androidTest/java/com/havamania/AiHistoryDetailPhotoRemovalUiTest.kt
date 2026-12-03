package com.havamania

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import java.io.ByteArrayOutputStream
import org.junit.Rule
import org.junit.Test

class AiHistoryDetailPhotoRemovalUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Test fun missingDetailRemovesMessagesAndAnOpenFullPhoto() {
        val image = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val bytes = ByteArrayOutputStream().also { image.compress(Bitmap.CompressFormat.JPEG, 90, it) }.toByteArray()
        image.recycle()
        val record = AiHistoryEntity(id = "record", userId = "A", title = "Özel sohbet",
            messages = listOf(AltikodChatMessage(isUser = true, text = "Özel fotoğraf açıklaması",
                photoCount = 1, attachmentIds = listOf("photo"))))
        val state = mutableStateOf<AiHistoryDetailState>(AiHistoryDetailState.Ready(record))
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                ProvideResponsiveLayout {
                    AiHistoryDetailBody(state.value, "A", "record", {}) { item, modifier ->
                        AiHistoryDetailMessages(item, modifier, AssistantPhotoAccess("A:record",
                            { _, _ -> bytes }, HistoryPhotoRecovery.DONE, {}, {}))
                    }
                }
            }
        }
        compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").performScrollTo().performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Büyütülmüş fotoğraf").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertIsDisplayed()
        compose.runOnIdle { state.value = AiHistoryDetailState.Missing }
        compose.onNodeWithText("Kayıt bulunamadı").assertIsDisplayed()
        compose.onNodeWithText("Özel fotoğraf açıklaması").assertDoesNotExist()
        compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertDoesNotExist()
        compose.onNodeWithText("Fotoğrafı kapat").assertDoesNotExist()
        compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertDoesNotExist()
    }
    @Test fun staleReadyStateCannotDisplayAnotherOwnersOrRoutesDetail() {
        val owner = mutableStateOf("A")
        val route = mutableStateOf("first")
        val state = mutableStateOf<AiHistoryDetailState>(AiHistoryDetailState.Ready(
            AiHistoryEntity(id = "first", userId = "A", summary = "A özel içeriği")))
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                AiHistoryDetailBody(state.value, owner.value, route.value, {}) { item, _ -> Text(item.summary) }
            }
        }
        compose.onNodeWithText("A özel içeriği").assertIsDisplayed()
        compose.runOnIdle { owner.value = "B" }
        compose.onNodeWithText("A özel içeriği").assertDoesNotExist()
        compose.runOnIdle { state.value = AiHistoryDetailState.Ready(AiHistoryEntity(id = "first", userId = "B", summary = "B içeriği")) }
        compose.onNodeWithText("B içeriği").assertIsDisplayed()
        compose.runOnIdle { route.value = "second" }
        compose.onNodeWithText("B içeriği").assertDoesNotExist()
    }
}
