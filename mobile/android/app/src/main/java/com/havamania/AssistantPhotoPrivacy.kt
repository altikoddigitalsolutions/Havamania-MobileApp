package com.havamania

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.distinctUntilChanged
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

internal data class AssistantPhotoPrivacy(val blocked: Boolean = false, val revision: Long = 0)

private fun photoPrivacy(prefs: SharedPreferences, owner: String): AssistantPhotoPrivacy {
    val values = prefs.all
    return AssistantPhotoPrivacy(values["withdraw_pending_$owner"] == true || values["photo_blocked_$owner"] == true,
        values["photo_revision_$owner"] as? Long ?: 0)
}

/** Observe across screens even while stopped; a revision also catches a rapid revoke/regrant. */
@Composable
internal fun rememberAssistantPhotoPrivacy(owner: String?): AssistantPhotoPrivacy {
    if (owner.isNullOrBlank() || owner == "legacy") return AssistantPhotoPrivacy()
    val context = LocalContext.current.applicationContext
    val prefs = remember(context) { context.getSharedPreferences("assistant_local_privacy", Context.MODE_PRIVATE) }
    var state by remember(prefs, owner) { mutableStateOf(photoPrivacy(prefs, owner)) }
    DisposableEffect(prefs, owner) {
        val keys = setOf("withdraw_pending_$owner", "photo_blocked_$owner", "photo_revision_$owner")
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == null || key in keys) state = photoPrivacy(prefs, owner)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        state = photoPrivacy(prefs, owner)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return state
}

internal fun assistantPhotoPrivacyChanges(context: Context, owner: String): kotlinx.coroutines.flow.Flow<AssistantPhotoPrivacy> =
    kotlinx.coroutines.flow.callbackFlow {
        val prefs = context.applicationContext.getSharedPreferences("assistant_local_privacy", Context.MODE_PRIVATE)
        val keys = setOf("withdraw_pending_$owner", "photo_blocked_$owner", "photo_revision_$owner")
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == null || key in keys) trySend(photoPrivacy(prefs, owner))
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(photoPrivacy(prefs, owner))
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.distinctUntilChanged()
