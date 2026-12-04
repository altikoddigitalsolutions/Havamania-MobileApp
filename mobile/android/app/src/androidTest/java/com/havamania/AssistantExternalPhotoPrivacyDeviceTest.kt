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
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AssistantExternalPhotoPrivacyDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val store = AndroidAssistantWithdrawalStore()
    private val gateway = WithdrawalTrackingConsentGateway(object : AssistantConsentGateway {
        override suspend fun load(owner: String) = doc
        override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean) = document.copy(accepted = true)
        override suspend fun revoke(owner: String) = Unit
    }, store)
    private val doc = AssistantConsentDocument(1, "Yerel izin testi", "a".repeat(64), accepted = true)
    private fun bytes(): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it); bitmap.recycle() }.toByteArray()
    }
    private fun clean(owner: String) {
        InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("assistant_local_privacy", Context.MODE_PRIVATE)
            .edit().remove("withdraw_pending_$owner").remove("photo_blocked_$owner").remove("photo_revision_$owner")
            .remove("health_blocked_$owner").remove("health_revision_$owner").commit()
    }
    private fun show(owner: String, read: suspend (String, String) -> ByteArray) {
        val id = UUID.randomUUID().toString()
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                AssistantHistoricalMessagePhotos(listOf(id), 1,
                    AssistantPhotoAccess("$owner:chat", read, HistoryPhotoRecovery.DONE, {}, {}, owner))
            }
        }
    }
    private fun waitPreview() = compose.waitUntil(10_000) {
        compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty()
    }
    @Test fun externalWithdrawalClosesLoadedFullPhotoUntilConfirmedReapproval() {
        val owner = "external-photo-${UUID.randomUUID()}"
        val calls = AtomicInteger(); val image = bytes()
        try {
            show(owner) { _, _ -> calls.incrementAndGet(); image }
            waitPreview(); compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").performClick()
            compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Büyütülmüş fotoğraf").fetchSemanticsNodes().isNotEmpty() }
            runBlocking { store.setPending(owner, true) }
            compose.waitUntil(5000) { compose.onAllNodesWithText("Fotoğraf erişimi kapalı. Asistan izinlerini kontrol et.").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Fotoğrafı kapat").assertDoesNotExist()
            compose.onNodeWithContentDescription("Büyütülmüş fotoğraf").assertDoesNotExist()
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertDoesNotExist()
            assertEquals(2, calls.get())
            runBlocking { store.setPending(owner, false) }
            compose.waitForIdle()
            assertTrue(runBlocking { store.photoBlocked(owner) })
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertDoesNotExist()
            runBlocking { gateway.save(owner, doc, false) }
            waitPreview(); assertEquals(3, calls.get())
            compose.onNodeWithText("Fotoğrafı kapat").assertDoesNotExist()
        } finally { clean(owner) }
    }
    @Test fun externalWithdrawalCancelsStalledDownloadWithoutWaitingForMoreBytes() {
        val owner = "external-photo-${UUID.randomUUID()}"
        AssistantPhotoLifecycleDeviceTest.Download().use { download ->
            try {
                show(owner) { _, _ -> download.read() }
                compose.waitUntil(10_000) { download.reading.get() }
                runBlocking { store.setPending(owner, true) }
                compose.waitUntil(5000) { download.finished.get() && download.permits.availablePermits == 1 }
                assertTrue(download.call.isCanceled)
                compose.onNodeWithText("Fotoğraf erişimi kapalı. Asistan izinlerini kontrol et.").assertIsDisplayed()
            } finally { clean(owner) }
        }
    }
    @Test fun otherOwnerDoesNotInvalidateButRapidRevokeRegrantDoes() {
        val owner = "external-photo-${UUID.randomUUID()}"
        val other = "external-photo-${UUID.randomUUID()}"
        val calls = AtomicInteger(); val image = bytes()
        try {
            show(owner) { _, _ -> calls.incrementAndGet(); image }; waitPreview()
            runBlocking { store.setPending(other, true) }
            compose.waitForIdle(); assertEquals(1, calls.get())
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertIsDisplayed()
            // Complete all commits while the main thread cannot deliver preference listeners.
            compose.runOnIdle { runBlocking(Dispatchers.IO) {
                store.setPending(owner, true); store.setPending(owner, false); gateway.save(owner, doc, false)
            } }
            compose.waitUntil(5000) { calls.get() == 2 }; waitPreview()
            assertFalse(runBlocking { store.photoBlocked(owner) })
        } finally { clean(owner); clean(other) }
    }
    @Test fun staleOrHealthOnlyConfirmationCannotRestorePhotoAccess() = runBlocking {
        val owner = "external-photo-${UUID.randomUUID()}"
        try {
            store.setPending(owner, true); store.setPending(owner, false)
            val old = store.beginHealthUpdate(owner, false)
            store.setPending(owner, true)
            assertFalse(store.confirmAssistantUpdate(owner, old, false))
            store.setPending(owner, false)
            val current = store.beginHealthUpdate(owner, false)
            assertFalse(store.confirmAssistantUpdate(owner, old, false))
            assertTrue(store.confirmHealthUpdate(owner, current, false))
            assertTrue(store.photoBlocked(owner))
            gateway.save(owner, doc, false)
            assertFalse(store.photoBlocked(owner))
        } finally { clean(owner) }
    }
}
