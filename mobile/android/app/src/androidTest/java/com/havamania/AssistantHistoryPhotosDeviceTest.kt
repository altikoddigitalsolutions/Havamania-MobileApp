package com.havamania

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AssistantHistoryPhotosDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun bytes(): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        return ByteArrayOutputStream().also {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it); bitmap.recycle()
        }.toByteArray()
    }
    private fun show(access: AssistantPhotoAccess, id: String) {
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                ProvideResponsiveLayout {
                    AiHistoryDetailMessages(AiHistoryEntity(title = "Fotoğraflı kayıt",
                        messages = listOf(AltikodChatMessage(isUser = true, text = "Bu fotoğrafı yorumla",
                            photoCount = 1, attachmentIds = listOf(id)))), photoAccess = access)
                }
            }
        }
    }
    @Test fun savedHistoryThumbnailOpensFullPhotoAndCloses() {
        val id = UUID.randomUUID().toString()
        val calls = CopyOnWriteArrayList<String>()
        val image = bytes()
        show(AssistantPhotoAccess("owner:record", { _, variant -> calls.add(variant); image },
            HistoryPhotoRecovery.DONE, {}, {}), id)
        compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").performScrollTo().performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Büyütülmüş fotoğraf").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertIsDisplayed()
        compose.onNodeWithText("Fotoğrafı kapat").performClick()
        compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertDoesNotExist()
        assertEquals(listOf("preview", "full"), calls.toList())
    }
    @Test fun deletedPhotoDoesNotOfferAnEndlessRetry() {
        val id = UUID.randomUUID().toString()
        show(AssistantPhotoAccess("owner:deleted", { _, _ -> throw AssistantPhotoReadFailure(
            PhotoReadProblem.NOT_FOUND, "Fotoğraf artık kullanılamıyor.") }, HistoryPhotoRecovery.DONE, {}, {}), id)
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Fotoğraf artık kullanılamıyor.").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Tekrar dene").assertDoesNotExist()
    }
}
