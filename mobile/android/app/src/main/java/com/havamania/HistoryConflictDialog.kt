package com.havamania

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.havamania.ui.theme.*

@Composable
internal fun HistoryConflictDialog(state: HistoryConflictState, owner: String,
    onChoose: (HistoryConflictChoice) -> Unit, onRefresh: (String) -> Unit, onClose: () -> Unit) {
    val review = when (state) {
        is HistoryConflictState.Ready -> state.review
        is HistoryConflictState.Applying -> state.review
        is HistoryConflictState.Checking -> state.review
        else -> null
    }
    val stateOwner = when (state) {
        is HistoryConflictState.Loading -> state.owner
        is HistoryConflictState.Failed -> state.owner
        else -> review?.local?.userId
    }
    if (stateOwner != owner) return
    val closeReview by rememberUpdatedState(onClose)
    DisposableEffect(Unit) { onDispose { closeReview() } }
    var choice by remember(review) { mutableStateOf<HistoryConflictChoice?>(null) }
    var showMessages by remember(review) { mutableStateOf(false) }
    val applying = state is HistoryConflictState.Applying || state is HistoryConflictState.Checking
    val colors = HavamaniaTheme.colors
    HavamaniaDialog(onDismissRequest = onClose, title = "Sohbet sürümlerini karşılaştır", text = "",
        confirmText = when (state) { is HistoryConflictState.Failed -> "Yenile"; is HistoryConflictState.Loading -> "Bekleniyor…"; is HistoryConflictState.Checking -> "Doğrulanıyor…"; else -> if (applying) "Uygulanıyor…" else "Seçimi uygula" },
        confirmEnabled = state is HistoryConflictState.Failed || state is HistoryConflictState.Ready && review?.remote != null && choice != null,
        dismissEnabled = !applying, dismissText = "Vazgeç",
        onConfirm = { if (state is HistoryConflictState.Failed) onRefresh(state.id) else choice?.let(onChoose) },
        content = {
            LazyColumn(Modifier.fillMaxWidth().testTag("history-conflict-versions").heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.55f).dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state is HistoryConflictState.Loading) item { Text("Sürümler sunucudan alınıyor…", color = colors.textPrimary) }
                if (state is HistoryConflictState.Failed) item { Text(state.message, color = colors.textPrimary) }
                if (review != null) {
                    item { Text(if (review.remote == null) "Sunucuda bu sohbet bulunamadı. Yerel kayıt korunuyor; otomatik olarak yeniden oluşturulmayacak."
                        else "Seçtiğin sürümün mesajları ve ek kayıtları kullanılacak. Diğer sürümün farklılıkları korunmayacak. Seçimi onaylamadan hiçbir kayıt değiştirilmez.", color = colors.textSecondary) }
                    for ((version, label, row) in listOf(Triple(HistoryConflictChoice.DEVICE, "Bu cihaz", review.local),
                        Triple(HistoryConflictChoice.CLOUD, "Sunucu", review.remote))) {
                        if (row == null) continue
                        item {
                            Row(Modifier.fillMaxWidth().selectable(selected = choice == version,
                                enabled = !applying && review.remote != null, role = Role.RadioButton,
                                onClick = { choice = version }).padding(vertical = 4.dp)) {
                                RadioButton(selected = choice == version, onClick = null, enabled = !applying && review.remote != null,
                                    colors = RadioButtonDefaults.colors(selectedColor = colors.accent, unselectedColor = colors.textMuted))
                                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                    Text(label, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                                    Text(row.title, color = colors.textPrimary)
                                    Text(row.summary, color = colors.textSecondary)
                                    Text("${row.messages.size} mesaj · ${row.messages.sumOf { maxOf(it.photoCount, it.attachmentIds.size) }} fotoğraf eki",
                                        color = colors.textSecondary)
                                }
                            }
                            HorizontalDivider(color = colors.textMuted.copy(alpha = 0.2f))
                        }
                        if (showMessages) itemsIndexed(row.messages, key = { index, _ -> "${version.name}-$index" }) { _, message ->
                            Column(Modifier.fillMaxWidth()) {
                                Text("$label · ${if (message.isUser) "Sen" else "Asistan"}", color = colors.accent)
                                Text(message.text, color = colors.textPrimary)
                            }
                        }
                    }
                    item { TextButton(onClick = { showMessages = !showMessages }, enabled = !applying) {
                        Text(if (showMessages) "Mesajları gizle" else "Mesajları göster", color = colors.accent, style = HavamaniaTheme.typography.label)
                    } }
                    if (choice != null && review.remote != null) item {
                        Text(if (choice == HistoryConflictChoice.CLOUD) "Onaylarsan bu cihazdaki bekleyen sürüm sunucudaki sürümle değiştirilecek."
                            else "Onaylarsan bu cihazdaki sürüm sunucuya gönderilecek. Sunucu bu sırada değişirse işlem duracak.", color = colors.textPrimary)
                    }
                }
            }
        })
}
