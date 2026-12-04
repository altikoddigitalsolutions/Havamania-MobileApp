package com.havamania

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.app.ActivityOptionsCompat
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Real Compose launcher/saveable state and registry; synthetic URI results, no media reads. */
class AssistantPhotoPickerRestorationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private class Registry : ActivityResultRegistry() {
        val launches = mutableListOf<Int>()
        override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>,
            input: I, options: ActivityOptionsCompat?) { launches += requestCode }
    }
    private fun body(registry: Registry, token: () -> String, results: MutableList<String>) = @Composable {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides object : ActivityResultRegistryOwner {
            override val activityResultRegistry = registry
        }) {
            val open = rememberAssistantPhotoPicker(token, { _, owner -> results += owner }, { error("No real launch expected") })
            TextButton(onClick = open) { Text("Fotoğraf seç") }
        }
    }
    private val uri = Uri.parse("content://qa.invalid/synthetic-photo")

    @Test fun restoredOldPendingStateCannotBlockNewSessionOrConsumeItsResult() {
        val registry = Registry()
        val results = mutableListOf<String>()
        var session = "process-old"
        val restoration = StateRestorationTester(compose)
        restoration.setContent(body(registry, { session }, results))
        compose.onNodeWithText("Fotoğraf seç").performClick()
        val old = registry.launches.single()
        // No recomposition before saving: old pending state is restored under a new process token.
        session = "process-new"
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Fotoğraf seç").performClick()
        val fresh = registry.launches.last()
        assertEquals(2, registry.launches.size); assertNotEquals(old, fresh)
        compose.runOnIdle { registry.dispatchResult(old, listOf(uri)); assertTrue(results.isEmpty()) }
        compose.onNodeWithText("Fotoğraf seç").performClick()
        assertEquals(2, registry.launches.size)
        compose.runOnIdle { registry.dispatchResult(fresh, listOf(uri)); assertEquals(listOf("process-new"), results) }
        compose.onNodeWithText("Fotoğraf seç").performClick()
        assertEquals(3, registry.launches.size)
    }
    @Test fun sameSessionRestorationKeepsPendingPickerAndDeliversOnce() {
        val registry = Registry()
        val results = mutableListOf<String>()
        val restoration = StateRestorationTester(compose)
        restoration.setContent(body(registry, { "same-session" }, results))
        compose.onNodeWithText("Fotoğraf seç").performClick()
        val code = registry.launches.single()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Fotoğraf seç").performClick()
        assertEquals(1, registry.launches.size)
        compose.runOnIdle { registry.dispatchResult(code, listOf(uri)); assertEquals(listOf("same-session"), results) }
        compose.onNodeWithText("Fotoğraf seç").performClick()
        assertEquals(2, registry.launches.size)
    }
    @Test fun accountChangeAllowsNewPickerAndOldResultCannotClearItsPendingRequest() {
        val registry = Registry()
        val results = mutableListOf<String>()
        val session = mutableStateOf("owner-A")
        compose.setContent(body(registry, { session.value }, results))
        compose.onNodeWithText("Fotoğraf seç").performClick()
        val old = registry.launches.single()
        compose.runOnIdle { session.value = "owner-B" }
        compose.onNodeWithText("Fotoğraf seç").performClick()
        val fresh = registry.launches.last()
        assertNotEquals(old, fresh)
        compose.runOnIdle { registry.dispatchResult(old, listOf(uri)); assertTrue(results.isEmpty()) }
        compose.onNodeWithText("Fotoğraf seç").performClick()
        assertEquals(2, registry.launches.size)
        compose.runOnIdle { registry.dispatchResult(fresh, emptyList<Uri>()); assertEquals(listOf("owner-B"), results) }
    }
}
