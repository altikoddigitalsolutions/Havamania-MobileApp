package com.havamania

import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.tasks.await
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Named demo Firebase app only. Never signs out or accesses the user's default account. */
class AssistantAuthSessionDeviceTest {
    @Test fun realInitialAuthCallbacksPreserveWorkAndOwnerChangesStillClearIt() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("firebaseEmulatorContract") == "true")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = FirebaseApp.initializeApp(instrumentation.targetContext,
            FirebaseOptions.Builder().setProjectId("demo-havamania-audit")
                .setApplicationId("1:1234567890:android:0000000000000000")
                .setApiKey("fake-emulator-api-key").build(), "session-${UUID.randomUUID()}")
        val auth = FirebaseAuth.getInstance(app).apply { useEmulator("127.0.0.1", 9096) }
        val events = Channel<String>(Channel.UNLIMITED)
        var draft = "unsent question"
        var photos = listOf("local-photo")
        var conversation = "existing-conversation"
        var resets = 0
        val sessions = AssistantSessionChanges("legacy") {
            resets++; draft = ""; photos = emptyList(); conversation = UUID.randomUUID().toString()
        }
        val listener = FirebaseAuth.AuthStateListener {
            val uid = it.currentUser?.uid ?: "legacy"
            sessions.update(uid); events.trySend(uid)
        }
        try { withTimeout(60_000) {
            auth.addAuthStateListener(listener)
            assertEquals("legacy", events.receive())
            instrumentation.runOnMainSync {
                assertEquals(0, resets); assertEquals("unsent question", draft)
                assertEquals(listOf("local-photo"), photos); assertEquals("existing-conversation", conversation)
            }
            val first = auth.signInAnonymously().await().user!!.uid
            assertEquals(first, events.receive())
            instrumentation.runOnMainSync {
                assertEquals(1, resets); assertEquals("", draft); assertTrue(photos.isEmpty())
                draft = "keep this draft"; photos = listOf("keep-photo"); conversation = "keep-conversation"
                auth.removeAuthStateListener(listener)
                auth.addAuthStateListener(listener)
            }
            assertEquals(first, events.receive())
            instrumentation.runOnMainSync {
                assertEquals(1, resets); assertEquals("keep this draft", draft)
                assertEquals(listOf("keep-photo"), photos); assertEquals("keep-conversation", conversation)
            }
            auth.signOut(); assertEquals("legacy", events.receive())
            val second = auth.signInAnonymously().await().user!!.uid
            assertNotEquals(first, second); assertEquals(second, events.receive())
            instrumentation.runOnMainSync { assertEquals(3, resets); assertEquals("", draft); assertTrue(photos.isEmpty()) }
        } } finally {
            auth.removeAuthStateListener(listener); auth.signOut(); events.close(); app.delete()
        }
    }
}
