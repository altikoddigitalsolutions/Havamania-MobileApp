package com.havamania

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.havamania.ui.theme.*
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AssistantLocalPhotoPrivacyDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val store = AndroidAssistantWithdrawalStore()
    private fun clean(owner: String) {
        InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("assistant_local_privacy", Context.MODE_PRIVATE)
            .edit().remove("withdraw_pending_$owner").remove("photo_blocked_$owner").remove("photo_revision_$owner")
            .remove("health_blocked_$owner").remove("health_revision_$owner").commit()
    }
    private fun show(owner: String) {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val bytes = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it); bitmap.recycle() }.toByteArray()
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                ProvideResponsiveLayout { ChatBubble(AltikodChatMessage(isUser = true, text = "Yerel fotoğraf mesajı", photoCount = 1),
                    colors, null, null, listOf(AssistantPhoto(bytes = bytes)),
                    AssistantPhotoAccess("$owner:local", { _, _ -> error("Local image must not fetch remote data") },
                        HistoryPhotoRecovery.DONE, {}, {}, owner)) }
            }
        }
    }
    @Test fun externalWithdrawalClosesLocalMessagePhotoWithoutAffectingOtherOwner() {
        val owner = "local-photo-${UUID.randomUUID()}"; val other = "local-photo-${UUID.randomUUID()}"
        try {
            show(owner)
            compose.waitUntil(10000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").performClick()
            compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertIsDisplayed()
            runBlocking { store.setPending(other, true) }; compose.waitForIdle()
            compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertIsDisplayed()
            runBlocking { store.setPending(owner, true) }
            compose.waitUntil(5000) { compose.onAllNodesWithText("Fotoğraf erişimi kapalı. Asistan izinlerini kontrol et.").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertDoesNotExist()
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertDoesNotExist()
            compose.onNodeWithText("Fotoğrafı kapat").assertDoesNotExist()
            compose.onNodeWithText("Yerel fotoğraf mesajı").assertIsDisplayed()
        } finally { clean(owner); clean(other) }
    }
    @Test fun persistedBlockPreventsLocalPhotoRenderingWhenBubbleMounts() {
        val owner = "local-photo-${UUID.randomUUID()}"
        try {
            runBlocking { store.setPending(owner, true); store.setPending(owner, false) }
            show(owner)
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertDoesNotExist()
            compose.onNodeWithText("Fotoğraf erişimi kapalı. Asistan izinlerini kontrol et.").assertIsDisplayed()
            assertTrue(runBlocking { store.photoBlocked(owner) })
        } finally { clean(owner) }
    }
}
