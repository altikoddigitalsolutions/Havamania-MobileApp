package com.havamania

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.havamania.ui.theme.HavamaniaTheme
import com.havamania.ui.theme.dialogMaterialColorsFor

@Composable
internal fun AssistantConsentDialog(state: AssistantConsentState, onSave: (Boolean) -> Unit,
    onRevoke: () -> Unit, onRetry: () -> Unit, onDismiss: () -> Unit) {
    if (!state.visible) return
    val colors = HavamaniaTheme.colors
    val doc = state.document
    val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.92f
    var health by remember(doc?.text_hash, doc?.health?.text_hash, doc?.accepted, doc?.health_accepted, doc?.health_sync_required) {
        mutableStateOf(doc?.accepted == true && doc.health_accepted)
    }
    MaterialTheme(colorScheme = dialogMaterialColorsFor(colors)) {
        Dialog(onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(color = colors.surface, shape = MaterialTheme.shapes.large,
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().heightIn(max = maxHeight)
                    .padding(12.dp).testTag("assistant_consent_dialog")) {
                Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Asistan izinleri", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    Column(Modifier.padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Bu izinler yapay zekâ asistanı içindir. Yalnızca tam selamlaşmalar cihazda yanıtlanır. Diğer mesajların ve mevcut hava bağlamın, izin verdiğinde asistan hizmetine gönderilir.",
                            color = colors.textSecondary)
                        if (state.busy) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                            Text(when (state.operation) {
                                ConsentOperation.SAVE -> "İzin seçimleri kaydediliyor…"
                                ConsentOperation.REVOKE -> "İzinlerin geri çekilmesi doğrulanıyor…"
                                else -> "İzin metni yükleniyor…"
                            }, color = colors.textPrimary)
                            Text("Bu pencereyi kapatabilirsiniz; işlem arka planda tamamlanır.", color = colors.textSecondary)
                        }
                        state.error?.let {
                            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                                Text(it, color = MaterialTheme.colorScheme.error)
                                if (state.attempt > 1) Text("Deneme ${state.attempt}",
                                    style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                            }
                        }
                        state.notice?.let { Text(it, color = colors.textPrimary) }
                        if (state.withdrawalPending) Text(
                            "İşlem tamamlanana kadar bu cihazdan uzak asistana gönderim durduruldu.", color = colors.textSecondary)
                        if (doc?.health_sync_required == true && !state.withdrawalPending) Text(
                            "Sağlık izninin sunucuda kaldırıldığı henüz doğrulanmadı. Bu cihaz profil sağlık bilgilerini göndermiyor. Seçimleri kaydederek yeniden deneyebilirsiniz.",
                            color = colors.textSecondary)
                        doc?.takeIf { state.notice == null && !state.withdrawalPending }?.let {
                            ConsentText(it.text)
                            it.health?.let { separate ->
                                HorizontalDivider()
                                Text("Sağlık bilgileri — isteğe bağlı", style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary)
                                ConsentText(separate.text)
                                Row(Modifier.fillMaxWidth().toggleable(value = health, enabled = !state.busy,
                                    role = Role.Checkbox, onValueChange = { checked -> health = checked }).padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = health, onCheckedChange = null, enabled = !state.busy)
                                    Text("Profil sağlık hassasiyetlerimin asistana gönderilmesine onay veriyorum.",
                                        color = colors.textPrimary, modifier = Modifier.weight(1f))
                                }
                                Text("Bu kutuyu işaretlemeden de uzak asistanı kullanabilirsiniz.", color = colors.textSecondary)
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (state.notice != null) TextButton(onClick = onRetry, enabled = !state.busy,
                            modifier = Modifier.fillMaxWidth()) { Text("İzinleri yeniden yönet")
                        } else if (state.retry == ConsentRetry.REVOKE) Button(onClick = onRetry,
                            enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                            Text("İzni geri çekmeyi tekrar dene")
                        } else if (doc != null) Button(onClick = { onSave(health) }, enabled = !state.busy && doc.isValid(),
                            modifier = Modifier.fillMaxWidth()) {
                            Text(if (doc.accepted) "Seçimleri kaydet" else "Onayla ve devam et")
                        } else TextButton(onClick = onRetry, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                            Text("Tekrar dene")
                        }
                        if (state.retry != ConsentRetry.REVOKE && state.notice == null) TextButton(onClick = onRevoke, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                            Text("Uzak asistan izinlerini geri çek")
                        }
                        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                            Text(if (state.busy || state.notice != null || state.withdrawalPending) "Kapat" else "Vazgeç")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsentText(text: String) {
    val colors = HavamaniaTheme.colors
    val uri = LocalUriHandler.current
    val context = LocalContext.current
    Text(text, color = colors.textPrimary)
    val links = remember(text) { Regex("https://[^\\s<>()]+")
        .findAll(text).map { it.value.trimEnd('.', ',') }.distinct().toList() }
    links.forEach { link ->
        TextButton(onClick = {
            runCatching { uri.openUri(link) }.onFailure {
                Toast.makeText(context, "Bağlantı açılamadı.", Toast.LENGTH_SHORT).show()
            }
        }) { Text(link) }
    }
}
