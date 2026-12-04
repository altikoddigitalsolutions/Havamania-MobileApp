package com.havamania

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest

@Composable
internal fun AssistantLegacyPhotoStatus(access: AssistantPhotoAccess) {
    if (rememberAssistantPhotoPrivacy(access.owner).blocked || access.locallyBlocked) {
        AssistantPhotoPrivacyNotice(access); return
    }
    Column {
        Text(when (access.recovery) {
            HistoryPhotoRecovery.LOADING -> "Fotoğraf kayıtları yükleniyor…"
            HistoryPhotoRecovery.DONE -> "Bu eski mesajın fotoğraf kaydı eşleştirilemedi."
            HistoryPhotoRecovery.UNAVAILABLE -> "Fotoğraf artık kullanılamıyor."
            else -> "Fotoğraf kayıtları alınamadı."
        })
        if (access.recovery == HistoryPhotoRecovery.FAILED || access.recovery == HistoryPhotoRecovery.IDLE)
            TextButton(onClick = access.recover) { Text("Fotoğrafları tekrar getir") }
    }
}

@Composable
internal fun AssistantHistoricalMessagePhotos(ids: List<String>, expectedCount: Int, access: AssistantPhotoAccess) {
    val privacy = rememberAssistantPhotoPrivacy(access.owner)
    key(access.key, privacy) {
        if (privacy.blocked || access.locallyBlocked) {
            AssistantPhotoPrivacyNotice(access)
        } else {
            var selected by remember { mutableStateOf<String?>(null) }
            val photos = ids.distinctBy { it.lowercase() }.take(4)
            Column {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(photos, key = { _, id -> id.lowercase() }) { index, id ->
                        RemoteAssistantPhoto(id, "preview", access, "Fotoğraf ${index + 1}, büyüt",
                            Modifier.size(112.dp).clip(RoundedCornerShape(12.dp)), onOpen = { selected = id })
                    }
                }
                if (expectedCount > photos.size) Text("${expectedCount - photos.size} fotoğrafın kaydı bulunamadı.")
            }
            selected?.let { id ->
                Dialog(onDismissRequest = { selected = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                    Column(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
                        TextButton(onClick = { selected = null }) { Text("Fotoğrafı kapat", color = Color.White) }
                        RemoteAssistantPhoto(id, "full", access, "Büyütülmüş fotoğraf",
                            Modifier.fillMaxWidth().weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteAssistantPhoto(id: String, variant: String, access: AssistantPhotoAccess,
    description: String, modifier: Modifier, onOpen: (() -> Unit)? = null) {
    var attempt by remember(access.key, id, variant) { mutableIntStateOf(0) }
    var bytes by remember(access.key, id, variant, attempt) { mutableStateOf<ByteArray?>(null) }
    var failure by remember(access.key, id, variant, attempt) { mutableStateOf<AssistantPhotoReadFailure?>(null) }
    var retryReady by remember(access.key, id, variant, attempt) { mutableStateOf(true) }
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, access.key, id, variant, attempt) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            // A stopped read may resume; completed photos and explicit errors must not refetch.
            if (bytes == null && failure == null) {
                try { bytes = access.read(id, variant) }
                catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                catch (error: Exception) {
                    val safe = error as? AssistantPhotoReadFailure ?: AssistantPhotoReadFailure(PhotoReadProblem.RETRY,
                        "Fotoğraf alınamadı. Bağlantını kontrol edip tekrar dene.")
                    retryReady = safe.retryAfter <= 0
                    failure = safe
                }
            }
        }
    }
    // Keep the cooldown independent of STARTED so backgrounding cannot leave the button disabled.
    LaunchedEffect(access.key, id, variant, attempt, failure) {
        val seconds = failure?.retryAfter ?: 0
        if (seconds > 0) kotlinx.coroutines.delay(seconds.coerceAtMost(86400) * 1000)
        retryReady = true
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        val error = failure
        val data = bytes
        if (error != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(error.message.orEmpty(), color = if (variant == "full") Color.White else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall)
                when (error.problem) {
                    PhotoReadProblem.NOT_FOUND -> Unit
                    PhotoReadProblem.BLOCKED -> TextButton(onClick = access.openPermissions) { Text("İzinleri aç") }
                    else -> TextButton(onClick = { attempt++ }, enabled = retryReady) { Text("Tekrar dene") }
                }
            }
        } else if (data != null) {
            val request = remember(context, data) { ImageRequest.Builder(context).data(data)
                .memoryCachePolicy(CachePolicy.DISABLED).diskCachePolicy(CachePolicy.DISABLED).build() }
            AsyncImage(model = request, contentDescription = description,
                contentScale = if (variant == "preview") ContentScale.Crop else ContentScale.Fit,
                onError = { failure = AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Fotoğraf görüntülenemedi.") },
                modifier = Modifier.fillMaxSize().then(if (onOpen != null) Modifier.clickable(onClickLabel = "Fotoğrafı büyüt", onClick = onOpen) else Modifier))
        } else CircularProgressIndicator(Modifier.size(24.dp))
    }
}

@Composable
internal fun AssistantPhotoPrivacyNotice(access: AssistantPhotoAccess) {
    Column {
        Text("Fotoğraf erişimi kapalı. Asistan izinlerini kontrol et.")
        TextButton(onClick = access.openPermissions) { Text("İzinleri aç") }
    }
}
