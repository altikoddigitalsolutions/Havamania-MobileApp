package com.havamania

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

/** Shared by the real chat and the offline device fixture. */
@Composable
internal fun rememberAssistantPhotoPicker(
    selectionToken: () -> String,
    onPhotos: (List<Uri>, String) -> Unit,
    onUnavailable: () -> Unit
): () -> Unit {
    val session = selectionToken()
    val currentSelection by rememberUpdatedState(selectionToken)
    val currentPhotos by rememberUpdatedState(onPhotos)
    val currentUnavailable by rememberUpdatedState(onUnavailable)
    // A new owner/conversation/process gets its own ActivityResult registration. An old result
    // cannot consume the pending request of a newly opened picker.
    return key(session) {
        var pendingToken by rememberSaveable { mutableStateOf<String?>(null) }
        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.PickMultipleVisualMedia(ASSISTANT_MAX_PHOTOS)
        ) { uris ->
            val token = pendingToken
            pendingToken = null
            if (token != null && token == currentSelection()) currentPhotos(uris, token)
        }
        val open: () -> Unit = open@ {
            val token = currentSelection()
            if (token != session) return@open
            if (pendingToken != null && pendingToken != token) pendingToken = null
            if (pendingToken != null) return@open
            pendingToken = token
            assistantPhotoPickerLaunch(
                launch = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onUnavailable = { pendingToken = null; currentUnavailable() }
            )
        }
        open
    }

}

internal fun assistantPhotoPickerLaunch(launch: () -> Unit, onUnavailable: () -> Unit) {
    try {
        launch()
    } catch (_: ActivityNotFoundException) {
        onUnavailable()
    } catch (_: SecurityException) {
        onUnavailable()
    }
}
