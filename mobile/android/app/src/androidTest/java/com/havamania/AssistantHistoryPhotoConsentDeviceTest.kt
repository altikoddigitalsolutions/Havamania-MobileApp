package com.havamania

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.havamania.ui.theme.*
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Production history UI + consent dialog/controller + durable privacy store + local stalled HTTP. */
class AssistantHistoryPhotoConsentDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private class Gateway : AssistantConsentGateway {
        @Volatile var doc = AssistantConsentDocument(1, "Yerel izin test metni", "a".repeat(64), accepted = true)
        val loads = AtomicInteger()
        val revokes = AtomicInteger()
        val saves = AtomicInteger()
        val result = CompletableDeferred<Unit>()
        override suspend fun load(owner: String): AssistantConsentDocument { loads.incrementAndGet(); return doc }
        override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean): AssistantConsentDocument {
            saves.incrementAndGet(); doc = document.copy(accepted = true); return doc
        }
        override suspend fun revoke(owner: String) { revokes.incrementAndGet(); result.await(); doc = doc.copy(accepted = false) }
    }
    private fun image(): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it); bitmap.recycle() }.toByteArray()
    }
    private fun fixture(failWithdrawal: Boolean) {
        val owner = "photo-consent-qa-${UUID.randomUUID()}"
        val store = AndroidAssistantWithdrawalStore()
        val gateway = Gateway()
        val first = UUID.randomUUID().toString()
        val second = UUID.randomUUID().toString()
        val calls = AtomicInteger()
        val restored = AtomicBoolean(false)
        val bytes = image()
        AssistantPhotoLifecycleDeviceTest.Download().use { download ->
            try {
                val services = AssistantHistoryPhotoServices({ owner }, WithdrawalTrackingConsentGateway(gateway, store),
                    read = { id, _, _ ->
                        calls.incrementAndGet()
                        if (restored.get()) bytes
                        else if (id == first) download.read()
                        else throw AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "İzin gerekli")
                    }, list = { _, _ -> error("Known attachments must not trigger list recovery") })
                val item = AiHistoryEntity(id = UUID.randomUUID().toString(), userId = owner, title = "Yerel fotoğraf testi",
                    messages = listOf(AltikodChatMessage(isUser = true, text = "Görseller", photoCount = 2,
                        attachmentIds = listOf(first, second))))
                compose.setContent {
                    val colors = ThemeFactory.createColors(AppTheme.DARK)
                    CompositionLocalProvider(LocalHavamaniaColors provides colors,
                        LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                        ProvideResponsiveLayout { AiHistoryDetailPhotoContent(item, owner, Modifier, services) {} }
                    }
                }
                compose.waitUntil(10_000) { download.reading.get() }
                compose.onNodeWithText("İzinleri aç").performScrollTo().performClick()
                compose.onNodeWithText("Uzak asistan izinlerini geri çek").performScrollTo().performClick()
                compose.waitUntil(5000) { gateway.revokes.get() == 1 && download.finished.get() && download.permits.availablePermits == 1 }
                assertTrue(download.call.isCanceled)
                assertTrue(runBlocking { AndroidAssistantWithdrawalStore().pending(owner) })
                assertEquals(2, calls.get())
                if (failWithdrawal) gateway.result.completeExceptionally(IOException("local offline fixture"))
                else gateway.result.complete(Unit)
                if (failWithdrawal) {
                    compose.waitUntil(5000) { compose.onAllNodesWithText("İzni geri çekmeyi tekrar dene").fetchSemanticsNodes().isNotEmpty() }
                    compose.onNodeWithText("Kapat").performScrollTo().performClick()
                    assertTrue(runBlocking { store.pending(owner) })
                    compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").assertCountEquals(0)
                    compose.onAllNodesWithContentDescription("Fotoğraf 2, büyüt").assertCountEquals(0)
                    assertEquals(2, calls.get())
                } else {
                    compose.waitUntil(5000) { compose.onAllNodesWithText("İzinleri yeniden yönet").fetchSemanticsNodes().isNotEmpty() }
                    assertFalse(runBlocking { store.pending(owner) })
                    compose.onNodeWithText("İzinleri yeniden yönet").performScrollTo().performClick()
                    restored.set(true)
                    compose.onNodeWithText("Onayla ve devam et").performScrollTo().performClick()
                    compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty()
                        && compose.onAllNodesWithContentDescription("Fotoğraf 2, büyüt").fetchSemanticsNodes().isNotEmpty() }
                    assertEquals(1, gateway.saves.get()); assertEquals(4, calls.get()); assertEquals(2, gateway.loads.get())
                    compose.onNodeWithTag("assistant_consent_dialog").assertDoesNotExist()
                }
            } finally {
                runBlocking { store.setPending(owner, false) }
                InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("assistant_local_privacy", Context.MODE_PRIVATE)
                    .edit().remove("health_blocked_$owner").remove("health_revision_$owner")
                    .remove("photo_blocked_$owner").remove("photo_revision_$owner").commit()
            }
        }
    }
    @Test fun revokeButtonCancelsDownloadAndReapprovalRestoresPhotos() = fixture(false)
    @Test fun failedWithdrawalKeepsPhotosBlockedAfterClosingDialog() = fixture(true)
    private fun externalReapproval(hidden: Boolean) {
        val owner = "photo-refresh-qa-${UUID.randomUUID()}"
        val store = AndroidAssistantWithdrawalStore()
        val gateway = Gateway()
        val bytes = image()
        try {
            runBlocking { store.setPending(owner, true) }
            val services = AssistantHistoryPhotoServices({ owner }, WithdrawalTrackingConsentGateway(gateway, store),
                read = { _, _, _ -> bytes }, list = { _, _ -> emptyList() })
            val item = AiHistoryEntity(id = UUID.randomUUID().toString(), userId = owner, title = "Yerel izin yenileme",
                messages = listOf(AltikodChatMessage(isUser = true, text = "Görsel", photoCount = 1,
                    attachmentIds = listOf(UUID.randomUUID().toString()))))
            compose.setContent {
                val colors = ThemeFactory.createColors(AppTheme.DARK)
                CompositionLocalProvider(LocalHavamaniaColors provides colors,
                    LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                    ProvideResponsiveLayout { AiHistoryDetailPhotoContent(item, owner, Modifier, services) {} }
                }
            }
            compose.onNodeWithText("İzinleri aç").performScrollTo().performClick()
            compose.waitUntil(5000) { compose.onAllNodesWithText("İzni geri çekmeyi tekrar dene").fetchSemanticsNodes().isNotEmpty() }
            if (hidden) compose.onNodeWithText("Kapat").performScrollTo().performClick()
            // A second screen's gateway confirms a new consent; the original dialog is not directly touched.
            runBlocking {
                store.setPending(owner, false)
                WithdrawalTrackingConsentGateway(gateway, AndroidAssistantWithdrawalStore()).save(owner, gateway.doc, false)
            }
            if (hidden) {
                compose.waitUntil(5000) { gateway.loads.get() == 1 }
                compose.onNodeWithTag("assistant_consent_dialog").assertDoesNotExist()
                compose.waitUntil(10000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
            } else {
                compose.waitUntil(5000) { compose.onAllNodesWithText("Seçimleri kaydet").fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithTag("assistant_consent_dialog").assertIsDisplayed()
                compose.onNodeWithText("Seçimleri kaydet").performScrollTo().assertIsEnabled()
                compose.onNodeWithText("İzni geri çekmeyi tekrar dene").assertDoesNotExist()
            }
            assertEquals(1, gateway.loads.get()); assertEquals(1, gateway.saves.get())
            assertEquals(0, gateway.revokes.get())
        } finally {
            InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("assistant_local_privacy", Context.MODE_PRIVATE)
                .edit().remove("withdraw_pending_$owner").remove("photo_blocked_$owner").remove("photo_revision_$owner")
                .remove("health_blocked_$owner").remove("health_revision_$owner").commit()
        }
    }
    @Test fun externalReapprovalRefreshesVisiblePendingDialog() = externalReapproval(false)
    @Test fun externalReapprovalDoesNotReopenDismissedDialog() = externalReapproval(true)
}
