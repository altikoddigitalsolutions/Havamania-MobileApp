package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Real controller and dialog; synthetic gateway, no Firebase account or real mutation. */
class AssistantConsentLifecycleDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var controller: AssistantConsentController
    private val mounted = mutableStateOf(true)
    private class Gateway : AssistantConsentGateway {
        val doc = AssistantConsentDocument(1, "İzin test metni", "a".repeat(64))
        val loads = AtomicInteger()
        val saves = AtomicInteger()
        val revokes = AtomicInteger()
        val loadResult = CompletableDeferred<AssistantConsentDocument>()
        val saveResult = CompletableDeferred<AssistantConsentDocument>()
        val revokeResult = CompletableDeferred<Unit>()
        override suspend fun load(owner: String): AssistantConsentDocument { loads.incrementAndGet(); return loadResult.await() }
        override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean): AssistantConsentDocument {
            saves.incrementAndGet(); return saveResult.await()
        }
        override suspend fun revoke(owner: String) { revokes.incrementAndGet(); revokeResult.await() }
    }
    private fun show(gateway: Gateway) {
        compose.setContent {
            val scope = rememberCoroutineScope()
            val current = remember { AssistantConsentController(scope, { "test-owner" }, gateway) }
            controller = current
            val state by current.state.collectAsState()
            DisposableEffect(current) { onDispose { current.close() } }
            LaunchedEffect(current) { current.open() }
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                TextButton(onClick = current::open) { Text("İzinleri aç") }
                if (mounted.value) AssistantConsentDialog(state, current::save, current::revoke, current::retry, current::dismiss)
            }
        }
        compose.waitUntil(5000) { ::controller.isInitialized && gateway.loads.get() == 1 }
    }
    @Test fun reopenedLoadSurvivesSameAccountNotificationWithoutDuplicateRequest() {
        val gateway = Gateway(); show(gateway)
        compose.onNodeWithText("Kapat").performScrollTo().performClick()
        compose.runOnIdle { controller.onAuthChanged() }
        compose.onNodeWithText("İzinleri aç").performClick()
        compose.onNodeWithText("İzin metni yükleniyor…").assertIsDisplayed()
        gateway.loadResult.complete(gateway.doc)
        compose.waitUntil(5000) { !controller.state.value.busy }
        compose.onNodeWithText("Onayla ve devam et").performScrollTo().assertIsEnabled()
        assertEquals(1, gateway.loads.get())
    }
    @Test fun savingSurvivesClosingReopeningAndCompositionRemountWithoutReplay() {
        val gateway = Gateway().apply { loadResult.complete(doc) }; show(gateway)
        compose.onNodeWithText("Onayla ve devam et").performScrollTo().performClick()
        compose.waitUntil(5000) { gateway.saves.get() == 1 }
        compose.onNodeWithText("Kapat").performScrollTo().performClick()
        compose.runOnIdle { controller.onAuthChanged(); mounted.value = false }
        compose.runOnIdle { mounted.value = true }
        compose.onNodeWithText("İzinleri aç").performClick()
        compose.onNodeWithText("İzin seçimleri kaydediliyor…").assertIsDisplayed()
        compose.onNodeWithText("Onayla ve devam et").performScrollTo().assertIsNotEnabled().performClick()
        gateway.saveResult.complete(gateway.doc.copy(accepted = true))
        compose.waitUntil(5000) { controller.state.value.allowed }
        compose.onNodeWithTag("assistant_consent_dialog").assertDoesNotExist()
        assertEquals(1, gateway.saves.get()); assertEquals(1, gateway.loads.get())
    }
    @Test fun hiddenWithdrawalFailureReopensAsBlockedRetryAndNeverReloadsApproval() {
        val gateway = Gateway().apply { loadResult.complete(doc) }; show(gateway)
        compose.onNodeWithText("Uzak asistan izinlerini geri çek").performScrollTo().performClick()
        compose.waitUntil(5000) { gateway.revokes.get() == 1 }
        compose.onNodeWithText("Kapat").performScrollTo().performClick()
        compose.runOnIdle { controller.onAuthChanged(); mounted.value = false }
        gateway.revokeResult.completeExceptionally(IOException("synthetic offline"))
        compose.waitUntil(5000) { !controller.state.value.busy }
        compose.runOnIdle { mounted.value = true; controller.onAuthChanged() }
        compose.onNodeWithText("İzinleri aç").performClick()
        compose.onNodeWithText("İzni geri çekmeyi tekrar dene").performScrollTo().assertIsEnabled()
        compose.onNodeWithText("Onayla ve devam et").assertDoesNotExist()
        assertFalse(controller.state.value.allowed)
        assertEquals(1, gateway.loads.get()); assertEquals(1, gateway.revokes.get())
    }
}
