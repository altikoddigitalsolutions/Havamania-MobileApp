package com.havamania

import android.app.Application
import android.content.ContentValues
import android.graphics.Bitmap
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.havamania.ui.theme.AssistantTone
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Production model + real named Auth SDK + isolated QA Room. No live account/backend mutations. */
class AssistantAccountIsolationDeviceTest {
    private suspend fun fixture(gateway: AssistantConsentGateway? = null, test: suspend (Application, FirebaseAuth, AiChatViewModel) -> Unit) {
        assumeTrue(InstrumentationRegistry.getArguments().getString("firebaseEmulatorContract") == "true")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val application = instrumentation.targetContext.applicationContext as Application
        check(application.packageName == "com.havamania.qa.lifecycle")
        check(FirebaseApp.getInstance().options.projectId == "demo-havamania-audit")
        check(FirebaseAuth.getInstance().currentUser == null)
        val app = FirebaseApp.initializeApp(application, FirebaseOptions.Builder()
            .setProjectId("demo-havamania-audit").setApplicationId("1:1234567890:android:0000000000000000")
            .setApiKey("fake-emulator-api-key").build(), "assistant-account-${UUID.randomUUID()}")
        val auth = FirebaseAuth.getInstance(app).apply { useEmulator("127.0.0.1", 9096) }
        val store = ViewModelStore()
        try { withTimeout(60_000) {
            auth.signInAnonymously().await()
            lateinit var model: AiChatViewModel
            instrumentation.runOnMainSync {
                model = ViewModelProvider(store, object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        AiChatViewModel(application, auth, gateway) as T
                })[AiChatViewModel::class.java]
                model.updateDraft("initial draft")
            }
            test(application, auth, model)
        } } finally {
            instrumentation.runOnMainSync { store.clear() }
            auth.signOut(); app.delete()
        }
    }
    private suspend fun waitFor(test: () -> Boolean) {
        withTimeout(10000) { while (!test()) delay(20) }
    }
    private fun main(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)
    @Test fun realInitialAuthCallbackKeepsDraftAndConversation() = runBlocking { fixture { _, auth, model ->
        val observed = CompletableDeferred<Unit>()
        val listener = FirebaseAuth.AuthStateListener { observed.complete(Unit) }
        var conversation = ""
        main { conversation = model.currentConversationId; auth.addAuthStateListener(listener) }
        try {
            observed.await()
            main {
                assertEquals("initial draft", model.draft)
                assertEquals(conversation, model.currentConversationId)
            }
        } finally { auth.removeAuthStateListener(listener) }
    } }
    @Test fun realLogoutAndNextAccountClearWorkAndCannotLoadPreviousOwnersHistory() = runBlocking { fixture { application, auth, model ->
        val first = auth.currentUser!!.uid
        val historyId = UUID.randomUUID().toString()
        val dao = WeatherDatabase.getDatabase(application).weatherDao()
        dao.insertAiHistory(AiHistoryEntity(id = historyId, userId = first, title = "A only", updatedAt = 100,
            messages = listOf(AltikodChatMessage(id = "a", text = "A private fixture"))))
        main { model.loadConversation(historyId) }
        waitFor { model.currentConversationId == historyId }
        main { model.assistantConsent.dismiss(); model.updateDraft("A unsent") }
        val resolver = application.contentResolver
        val uri = checkNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "QA-Isolation-${UUID.randomUUID()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Havamania-QA")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }))
        try {
            val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
            try { resolver.openOutputStream(uri)!!.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) } }
            finally { bitmap.recycle() }
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            main { model.addPhotos(listOf(uri)) }
            waitFor { model.selectedPhotos.size == 1 }
            val oldPhotoToken = model.photoSelectionToken()
            auth.signOut()
            waitFor { model.currentConversationId != historyId && model.draft.isEmpty() }
            main {
                assertTrue(model.messages.value.isEmpty()); assertTrue(model.selectedPhotos.isEmpty())
                assertFalse(model.isSending.value); assertFalse(model.assistantConsent.state.value.allowed)
            }
            val guestConversation = model.currentConversationId
            val second = auth.signInAnonymously().await().user!!.uid
            assertNotEquals(first, second)
            waitFor { model.currentConversationId != guestConversation }
            main { model.assistantConsent.dismiss(); model.addPhotos(listOf(uri), oldPhotoToken) }
            main { assertFalse(model.preparingPhotos); assertTrue(model.selectedPhotos.isEmpty()) }
            main { model.loadConversation(historyId) }
            waitFor { model.requestState.value == AssistantRequestState.ERROR }
            main { assertTrue(model.messages.value.isEmpty()); assertNotEquals(historyId, model.currentConversationId) }
            assertNotNull(dao.getAiHistoryItem(historyId, first))
            assertNull(dao.getAiHistoryItem(historyId, second))
        } finally { resolver.delete(uri, null, null) }
    } }
    @Test fun realLogoutDuringPrivacyLookupCancelsPhotoAccess() = runBlocking { fixture { _, auth, model ->
        val owner = auth.currentUser!!.uid
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val store = AndroidAssistantWithdrawalStore()
        val task = async {
            validateAssistantPhotoAccess(owner, { auth.currentUser?.uid }, {
                entered.complete(Unit)
                release.await()
                store.pending(owner)
            }, { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "blocked") })
        }
        entered.await()
        main { auth.signOut() }
        waitFor { model.activeOwner.value == "legacy" }
        release.complete(Unit)
        try { task.await(); fail("Old owner photo access must be cancelled") }
        catch (_: CancellationException) { assertTrue(task.isCancelled) }
    } }
    @Test fun realPersistentWithdrawalIsReopenedAndDoesNotBlockNextAccount() = runBlocking { fixture { _, auth, model ->
        val first = auth.currentUser!!.uid
        val firstToken = model.photoSelectionToken()
        val store = AndroidAssistantWithdrawalStore()
        try {
            store.setPending(first, true)
            // New store instance proves this is a persisted privacy decision, not a fake callback flag.
            val reopened = AndroidAssistantWithdrawalStore()
            assertTrue(reopened.pending(first))
            try {
                validateAssistantPhotoAccess(first, { auth.currentUser?.uid }, { reopened.pending(first) },
                    { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "blocked") })
                fail("Pending withdrawal must block photo access")
            } catch (error: AssistantPhotoReadFailure) { assertEquals(PhotoReadProblem.BLOCKED, error.problem) }
            main { auth.signOut() }
            waitFor { model.activeOwner.value == "legacy" }
            val second = auth.signInAnonymously().await().user!!.uid
            waitFor { model.activeOwner.value == second }
            assertNotEquals(first, second)
            assertNotEquals(firstToken, model.photoSelectionToken())
            assertFalse(reopened.pending(second))
            validateAssistantPhotoAccess(second, { auth.currentUser?.uid }, { reopened.pending(second) },
                { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "blocked") })
            assertTrue(reopened.pending(first))
            reopened.setPending(first, false)
            assertFalse(AndroidAssistantWithdrawalStore().pending(first))
        } finally { store.setPending(first, false) }
    } }
    private suspend fun attachPrivacyFixture(application: Application, model: AiChatViewModel): android.net.Uri {
        val resolver = application.contentResolver
        val uri = checkNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "QA-Privacy-${UUID.randomUUID()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Havamania-QA")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }))
        try {
            val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
            try { resolver.openOutputStream(uri)!!.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) } }
            finally { bitmap.recycle() }
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            main { model.assistantConsent.dismiss(); model.addPhotos(listOf(uri)) }
            waitFor { model.selectedPhotos.size == 1 && !model.preparingPhotos }
            return uri
        } catch (error: Throwable) { resolver.delete(uri, null, null); throw error }
    }
    private suspend fun reapprovePrivacy(owner: String, store: AndroidAssistantWithdrawalStore) {
        val doc = AssistantConsentDocument(1, "Yerel test izni", "a".repeat(64), accepted = true)
        WithdrawalTrackingConsentGateway(object : AssistantConsentGateway {
            override suspend fun load(owner: String) = doc
            override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean) = doc
            override suspend fun revoke(owner: String) = Unit
        }, store).save(owner, doc, false)
    }
    private fun cleanPrivacy(application: Application, owner: String) {
        application.getSharedPreferences("assistant_local_privacy", android.content.Context.MODE_PRIVATE).edit()
            .remove("withdraw_pending_$owner").remove("photo_blocked_$owner").remove("photo_revision_$owner")
            .remove("health_blocked_$owner").remove("health_revision_$owner").commit()
    }
    @Test fun externalWithdrawalClearsSelectedPhotosAndRejectsOldPickerResult() = runBlocking { fixture { application, auth, model ->
        val owner = auth.currentUser!!.uid
        val store = AndroidAssistantWithdrawalStore()
        val uri = attachPrivacyFixture(application, model)
        try {
            main { model.updateDraft("Taslağımı koru") }
            val old = model.photoSelectionToken()
            store.setPending(owner, true)
            waitFor { model.photoAccessBlocked && model.selectedPhotos.isEmpty() && !model.preparingPhotos }
            main {
                assertEquals("Taslağımı koru", model.draft)
                assertNotEquals(old, model.photoSelectionToken())
                model.addPhotos(listOf(uri), old)
                model.addPhotos(listOf(uri))
                assertFalse(model.preparingPhotos); assertTrue(model.selectedPhotos.isEmpty())
                assertFalse(model.sendMessage("Fotoğrafımı yorumla", fromDraft = true))
                assertTrue(model.messages.value.isEmpty()); assertFalse(model.isSending.value)
            }
            store.setPending(owner, false)
            assertTrue(store.photoBlocked(owner))
            reapprovePrivacy(owner, store)
            waitFor { !model.photoAccessBlocked }
            main {
                assertTrue(model.selectedPhotos.isEmpty())
                assertEquals("Taslağımı koru", model.draft)
                model.assistantConsent.dismiss()
                model.addPhotos(listOf(uri), old)
                assertFalse(model.preparingPhotos)
                model.addPhotos(listOf(uri))
            }
            waitFor { model.selectedPhotos.size == 1 && !model.preparingPhotos }
        } finally { application.contentResolver.delete(uri, null, null); cleanPrivacy(application, owner) }
    } }
    @Test fun rapidRevokeAndReapprovalStillDiscardUnsentPhoto() = runBlocking { fixture { application, auth, model ->
        val owner = auth.currentUser!!.uid
        val store = AndroidAssistantWithdrawalStore()
        val uri = attachPrivacyFixture(application, model)
        try {
            val old = model.photoSelectionToken()
            main { runBlocking(Dispatchers.IO) {
                store.setPending(owner, true); store.setPending(owner, false); reapprovePrivacy(owner, store)
            } }
            waitFor { model.photoSelectionToken() != old && model.selectedPhotos.isEmpty() }
            assertFalse(model.photoAccessBlocked)
            assertFalse(store.photoBlocked(owner))
        } finally { application.contentResolver.delete(uri, null, null); cleanPrivacy(application, owner) }
    } }

    @Test fun remoteConsentRefreshDiscardsPhotosButKeepsDraftAndRejectsOldPickerResult() = runBlocking {
        val gateway = object : AssistantConsentGateway {
            @Volatile var document = AssistantConsentDocument(1, "Yerel uzak izin testi", "a".repeat(64), accepted = true)
            override suspend fun load(owner: String) = document
            override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean): AssistantConsentDocument = error("No approval writes expected")
            override suspend fun revoke(owner: String): Unit = error("No withdrawal writes expected")
        }
        fixture(gateway) { application, auth, model ->
            val owner = auth.currentUser!!.uid
            waitFor { model.assistantConsent.state.value.allowed }
            val uri = attachPrivacyFixture(application, model)
            try {
                val oldToken = model.photoSelectionToken()
                main { model.updateDraft("Uzak izin değişince taslağımı koru"); model.assistantConsent.onForeground() }
                gateway.document = gateway.document.copy(accepted = false)
                main { model.assistantConsent.onForeground() }
                waitFor { model.remoteConsentBlocked && model.selectedPhotos.isEmpty() && !model.preparingPhotos }
                assertFalse(AndroidAssistantWithdrawalStore().pending(owner))
                assertFalse(AndroidAssistantWithdrawalStore().photoBlocked(owner))
                main {
                    assertEquals("Uzak izin değişince taslağımı koru", model.draft)
                    assertNotEquals(oldToken, model.photoSelectionToken())
                    model.addPhotos(listOf(uri), oldToken)
                    assertFalse(model.preparingPhotos)
                    assertFalse(model.sendMessage("Bu fotoğrafı yorumla", fromDraft = true))
                    assertTrue(model.messages.value.isEmpty()); assertFalse(model.isSending.value)
                }
                waitFor { !model.assistantConsent.state.value.busy }
                gateway.document = gateway.document.copy(accepted = true)
                main { model.assistantConsent.onForeground() }
                waitFor { model.assistantConsent.state.value.allowed && !model.remoteConsentBlocked }
                main {
                    model.assistantConsent.dismiss()
                    assertTrue(model.selectedPhotos.isEmpty())
                    model.addPhotos(listOf(uri), oldToken)
                    assertFalse(model.preparingPhotos)
                    model.addPhotos(listOf(uri))
                }
                waitFor { model.selectedPhotos.size == 1 && !model.preparingPhotos }
                assertEquals("Uzak izin değişince taslağımı koru", model.draft)
            } finally { application.contentResolver.delete(uri, null, null); cleanPrivacy(application, owner) }
        }
    }
}
