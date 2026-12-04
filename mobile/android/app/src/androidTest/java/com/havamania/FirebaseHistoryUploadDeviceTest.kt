package com.havamania

import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.Source
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class FirebaseHistoryUploadDeviceTest {
    @Test fun transactionsProtectNewerVersionsDeletedRowsAndAccountIsolation() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("firebaseEmulatorContract") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nonce = UUID.randomUUID().toString()
        val app = FirebaseApp.initializeApp(context, FirebaseOptions.Builder()
            .setProjectId("demo-havamania-audit").setApplicationId("1:1234567890:android:0000000000000000")
            .setApiKey("fake-emulator-api-key").build(), "history-upload-$nonce")
        val auth = FirebaseAuth.getInstance(app).apply { useEmulator("127.0.0.1", 9096) }
        val db = FirebaseFirestore.getInstance(app).apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder().setPersistenceEnabled(false).build()
            useEmulator("127.0.0.1", 8086)
        }
        try { withTimeout(120000) {
            val owner = auth.createUserWithEmailAndPassword("history-$nonce@example.invalid", "local-test-password")
                .await().user!!.uid
            val item = AiHistoryEntity(id = UUID.randomUUID().toString(), userId = owner,
                title = "Original", timestamp = 1, updatedAt = 100, pendingUpload = true)
            val document = db.collection("users").document(owner).collection("ai_history").document(item.id)
            fun checkOwner() { if (auth.currentUser?.uid != owner) throw CancellationException("Owner changed") }
            uploadHistoryTransaction(db, item, ::checkOwner)
            uploadHistoryTransaction(db, item, ::checkOwner) // lost acknowledgement: same content, no overwrite
            val first = item.copy(title = "Device one", updatedAt = 200, syncedUpdatedAt = 100)
            val second = item.copy(title = "Device two", updatedAt = 300, syncedUpdatedAt = 100)
            val attempts = listOf(first, second).map { edit -> async(Dispatchers.IO) {
                runCatching { uploadHistoryTransaction(db, edit, ::checkOwner) }
            } }.awaitAll()
            assertEquals(1, attempts.count { it.isSuccess })
            assertEquals(1, attempts.count { it.exceptionOrNull() is HistoryUploadConflict })
            val winner = document.get(Source.SERVER).await().toObject(AiHistoryEntity::class.java)!!
            assertTrue(winner.title == first.title || winner.title == second.title)
            val stale = item.copy(title = "Old retry with fast clock", updatedAt = 999999, syncedUpdatedAt = 100)
            assertTrue(runCatching { uploadHistoryTransaction(db, stale, ::checkOwner) }
                .exceptionOrNull() is HistoryUploadConflict)
            assertEquals(winner.title, document.get(Source.SERVER).await().getString("title"))
            document.update("title", "Changed after review").await()
            assertTrue(runCatching { uploadHistoryTransaction(db,
                winner.copy(title = "Explicit local choice", updatedAt = winner.updatedAt + 1,
                    syncedUpdatedAt = winner.updatedAt), ::checkOwner, reviewedRemote = winner) }
                .exceptionOrNull() is HistoryUploadConflict)
            assertEquals("Changed after review", document.get(Source.SERVER).await().getString("title"))
            document.set(winner).await()
            val next = winner.copy(title = "Valid edit", updatedAt = winner.updatedAt + 1,
                syncedUpdatedAt = winner.updatedAt, pendingUpload = true)
            uploadHistoryTransaction(db, next, ::checkOwner, reviewedRemote = winner)
            var pendingProof = next.copy(pendingUpload = true, syncedUpdatedAt = winner.updatedAt)
            var recoveredAcks = 0
            val lostReview = HistoryConflictReview(winner.copy(title = next.title, pendingUpload = true), winner)
            assertTrue(verifyHistoryResolution(lostReview, HistoryConflictChoice.DEVICE, { pendingProof },
                { readHistoryRemote(db, owner, item.id, ::checkOwner) }, {
                    recoveredAcks++
                    pendingProof = it.copy(pendingUpload = false, syncedUpdatedAt = it.updatedAt)
                }, { checkOwner() }))
            assertEquals(1, recoveredAcks)
            assertEquals(next.title, document.get(Source.SERVER).await().getString("title"))
            document.delete().await()
            assertTrue(runCatching { uploadHistoryTransaction(db, next.copy(updatedAt = next.updatedAt + 1,
                syncedUpdatedAt = next.updatedAt), ::checkOwner) }.exceptionOrNull() is HistoryUploadConflict)
            assertFalse(document.get(Source.SERVER).await().exists())
            val legacyId = UUID.randomUUID().toString()
            val legacy = db.collection("users").document(owner).collection("ai_history").document(legacyId)
            legacy.set(mapOf("title" to "Legacy", "timestamp" to 1L, "updatedAt" to 100L)).await()
            uploadHistoryTransaction(db, item.copy(id = legacyId, title = "Legacy edit", updatedAt = 200,
                syncedUpdatedAt = 100), ::checkOwner)
            assertEquals(owner, legacy.get(Source.SERVER).await().getString("userId"))
            legacy.update("userId", "foreign-owner").await()
            assertTrue(runCatching { uploadHistoryTransaction(db, item.copy(id = legacyId, updatedAt = 300,
                syncedUpdatedAt = 200), ::checkOwner) }.exceptionOrNull() is HistoryUploadConflict)
            legacy.delete().await()
            auth.createUserWithEmailAndPassword("history-other-$nonce@example.invalid", "local-test-password").await()
            assertTrue(runCatching { uploadHistoryTransaction(db, item, ::checkOwner) }
                .exceptionOrNull() is CancellationException)
            val denied = runCatching { document.get(Source.SERVER).await() }.exceptionOrNull()
            assertTrue(denied is FirebaseFirestoreException && denied.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
        } } finally {
            auth.signOut()
            db.terminate().await()
            app.delete()
        }
    }
}
