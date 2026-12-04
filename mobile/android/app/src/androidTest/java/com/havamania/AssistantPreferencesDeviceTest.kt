package com.havamania

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.test.platform.app.InstrumentationRegistry
import com.havamania.ui.theme.*
import java.io.File
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class AssistantPreferencesDeviceTest {
    @Test fun ownerToneAndOptoutSurviveReopenWithoutCrossAccountValues() = runBlocking {
        val file = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,
            "assistant-prefs-${UUID.randomUUID()}.preferences_pb")
        var scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            var store = PreferenceDataStoreFactory.create(scope = scope) { file }
            store.edit {
                it[stringPreferencesKey("havamania:A:user_interests")] = "kamp, kultur, kamp"
                it[stringPreferencesKey("havamania:A:assistant_tone")] = AssistantTone.DETAYLI_UZMAN.name
                it[stringPreferencesKey("havamania:B:user_interests")] = "bisiklet"
                it[stringPreferencesKey("havamania:B:assistant_tone")] = AssistantTone.KISA_NET.name
            }
            val a = ThemeManager.getAssistantPreferences(store, "A").first()
            val b = ThemeManager.getAssistantPreferences(store, "B").first()
            assertEquals("A", a.owner); assertEquals(listOf("kamp", "kultur"), a.interests)
            assertEquals(AssistantTone.DETAYLI_UZMAN, a.tone)
            assertEquals(listOf("bisiklet"), b.interests); assertEquals(AssistantTone.KISA_NET, b.tone)
            store.edit { it[booleanPreferencesKey("havamania:A:personalization_enabled")] = false }
            scope.coroutineContext[Job]!!.cancelAndJoin()
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            store = PreferenceDataStoreFactory.create(scope = scope) { file }
            val off = ThemeManager.getAssistantPreferences(store, "A").first()
            assertFalse(off.personalizationEnabled); assertTrue(off.interests.isEmpty())
            assertEquals(AssistantTone.DETAYLI_UZMAN, off.tone)
            assertEquals(listOf("bisiklet"), ThemeManager.getAssistantPreferences(store, "B").first().interests)
            assertEquals(AssistantTone.DENGELI, ThemeManager.getAssistantPreferences(store, "C").first().tone)
            for (guest in listOf("", "legacy")) {
                val state = ThemeManager.getAssistantPreferences(store, guest).first()
                assertFalse(state.personalizationEnabled); assertTrue(state.interests.isEmpty())
                assertEquals(AssistantTone.DENGELI, state.tone)
            }
        } finally { scope.coroutineContext[Job]!!.cancelAndJoin(); file.delete() }
    }
    @Test fun eachReadContainsOneCompleteToneAndInterestRevision() = runBlocking {
        val file = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,
            "assistant-atomic-${UUID.randomUUID()}.preferences_pb")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(scope = scope) { file }
            repeat(20) { revision ->
                val tone = if (revision % 2 == 0) AssistantTone.SAMIMI else AssistantTone.RESMI
                store.edit {
                    it[stringPreferencesKey("havamania:A:assistant_tone")] = tone.name
                    it[stringPreferencesKey("havamania:A:user_interests")] = "revision-$revision"
                }
                val state = ThemeManager.getAssistantPreferences(store, "A").first()
                assertEquals(tone, state.tone); assertEquals(listOf("revision-$revision"), state.interests)
            }
            store.edit { it[stringPreferencesKey("havamania:A:assistant_tone")] = "invalid-old-tone" }
            assertEquals(AssistantTone.DENGELI, ThemeManager.getAssistantPreferences(store, "A").first().tone)
        } finally { scope.coroutineContext[Job]!!.cancelAndJoin(); file.delete() }
    }
}
