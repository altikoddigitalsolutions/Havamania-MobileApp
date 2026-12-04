package com.havamania

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.havamania.ui.theme.HavamaniaDialog
import com.havamania.ui.theme.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiHistoryScreen(
    onBack: () -> Unit,
    onNavigateToChat: (String) -> Unit,
    viewModel: AiHistoryViewModel = viewModel()
) {
    val conflictState by viewModel.conflictState.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val listStatus by viewModel.listStatus.collectAsStateWithLifecycle()
    val uploading by viewModel.uploading.collectAsStateWithLifecycle()
    val uploadError by viewModel.uploadError.collectAsStateWithLifecycle()
    val syncFailed by viewModel.syncFailed.collectAsStateWithLifecycle()
    val pendingCount = historyItems.count { it.pendingUpload }
    val deleting by viewModel.deleting.collectAsStateWithLifecycle()
    val deleteError by viewModel.deleteError.collectAsStateWithLifecycle()
    val owner by viewModel.detailOwner.collectAsStateWithLifecycle()
    val confirmedEmptyOwner by viewModel.confirmedEmptyOwner.collectAsStateWithLifecycle()
    val themeColors = HavamaniaTheme.colors

    var showDeleteConfirm by remember(owner) { mutableStateOf(false) }
    var itemToDelete by remember(owner) { mutableStateOf<String?>(null) }

    HavamaniaScreen(
        topBar = {
            HavamaniaTopBar(
                title = "ASİSTAN GEÇMİŞİ",
                onBack = onBack,
                actions = {
                    if (historyItems.isNotEmpty()) {
                        IconButton(enabled = !deleting, onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Rounded.DeleteSweep, "Tüm sohbet geçmişini sil", tint = themeColors.textPrimary)
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (deleting || deleteError != null || pendingCount > 0 || uploadError != null || syncFailed) {
                AiHistoryNoticePanel {
                    if (deleting) {
                        AiHistoryDeletionNotice(true, null, viewModel::retryDeletion)
                    } else if (deleteError != null) {
                        AiHistoryDeletionNotice(false, deleteError, viewModel::retryDeletion)
                    } else if (pendingCount > 0 || uploadError != null) {
                        Text(uploadError ?: "$pendingCount sohbet için sunucu onayı bekleniyor.", color = themeColors.textPrimary)
                        TextButton(enabled = !uploading, onClick = viewModel::retryPendingUploads) {
                            Text(if (uploading) "Gönderiliyor…" else "Yeniden gönder")
                        }
                    }
                    if (syncFailed && !deleting) {
                        Text("Hesap geçmişi senkronize edilemedi.", color = themeColors.textPrimary)
                        TextButton(onClick = viewModel::retryHistorySync) { Text("Senkronizasyonu tekrar dene") }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (historyItems.isEmpty()) {
                AiHistoryWithoutItems(
                    listStatus, confirmedEmpty = owner == "legacy" || confirmedEmptyOwner == owner,
                    onRetry = viewModel::loadHistory
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(historyItems, key = { it.id }) { item ->
                        AiHistoryCard(
                            item = item,
                            enabled = !deleting,
                            onClick = { if (!viewModel.deleting.value) onNavigateToChat(item.id) },
                            onDelete = { if (!viewModel.deleting.value) itemToDelete = item.id },
                            onCompare = if (owner == "legacy") null else ({ viewModel.reviewHistory(item.id) }), compareEnabled = !deleting && !uploading
                        )
                    }
                }
            }
        }

        HistoryConflictDialog(conflictState, owner, viewModel::chooseHistoryVersion,
            viewModel::reviewHistory, viewModel::closeHistoryReview)

        if (showDeleteConfirm) {
            HavamaniaDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = "Geçmişi Temizle?",
                text = "Tüm AI sohbet geçmişiniz kalıcı olarak silinecektir. Devam etmek istiyor musunuz?",
                confirmText = "Temizle",
                confirmColor = themeColors.error,
                icon = Icons.Rounded.DeleteSweep,
                onConfirm = {
                    viewModel.clearAll()
                    showDeleteConfirm = false
                }
            )
        }

        if (itemToDelete != null) {
            HavamaniaDialog(
                onDismissRequest = { itemToDelete = null },
                title = "Sohbeti Sil?",
                text = "Bu sohbet kaydı kalıcı olarak silinecektir.",
                confirmText = "Sil",
                confirmColor = themeColors.error,
                icon = Icons.Rounded.DeleteOutline,
                onConfirm = {
                    itemToDelete?.let { viewModel.deleteItem(it) }
                    itemToDelete = null
                }
            )
        }
    }
}

@Composable
fun AiHistoryCard(
    item: AiHistorySummary,
    enabled: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onCompare: (() -> Unit)? = null,
    compareEnabled: Boolean = enabled
) {
    val themeColors = HavamaniaTheme.colors
    val dateFormat = remember { SimpleDateFormat("d MMM, HH:mm", Locale("tr")) }
    val dateStr = remember(item.timestamp) { dateFormat.format(Date(item.timestamp)) }

    HavamaniaGlassCard(
        onClick = if (enabled) onClick else null,
        alpha = if (themeColors.isDark) 0.5f else 0.7f,
        cornerRadius = 24.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(themeColors.accent.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.HistoryEdu, null, tint = themeColors.accent, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = item.title,
                        style = HavamaniaTheme.typography.cardTitle.copy(
                            fontSize = 15.sp,
                            lineHeight = 20.sp
                        ),
                        color = themeColors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.cityName != null) {
                        Surface(
                            color = themeColors.accent.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                item.cityName,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = HavamaniaTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                                color = themeColors.accent
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.summary,
                    style = HavamaniaTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                    color = themeColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dateStr,
                    style = HavamaniaTheme.typography.caption.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    ),
                    color = themeColors.textMuted.copy(alpha = 0.8f)
                )
                if (item.pendingUpload && onCompare != null) {
                    TextButton(enabled = compareEnabled, onClick = onCompare) { Text("Sürümleri karşılaştır", color = themeColors.accent, style = HavamaniaTheme.typography.label) }
                }
            }

            IconButton(onClick = onDelete, enabled = enabled, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    "Sohbeti sil",
                    tint = themeColors.textMuted.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
internal fun AiHistoryNoticePanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), color = HavamaniaTheme.colors.surface) {
        Column(
            Modifier.navigationBarsPadding()
                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.4f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
internal fun AiHistoryWithoutItems(status: AiHistoryListStatus, confirmedEmpty: Boolean, onRetry: () -> Unit) {
    when (status) {
        AiHistoryListStatus.LOADING -> HavamaniaLoading(text = "Sohbet geçmişi yükleniyor…")
        AiHistoryListStatus.FAILED -> HavamaniaErrorState(
            title = "Geçmiş yüklenemedi",
            description = "Cihazdaki sohbet geçmişi okunamadı.",
            onRetry = onRetry
        )
        AiHistoryListStatus.READY -> AiHistoryEmptyState(confirmedEmpty)
    }
}

@Composable
private fun AiHistoryEmptyState(confirmedEmpty: Boolean) {
    HavamaniaEmptyState(
        icon = Icons.Rounded.HistoryEdu,
        title = if (confirmedEmpty) "Henüz bir sohbet geçmişin yok." else "Bu cihazda sohbet kaydı yok.",
        description = if (confirmedEmpty) {
            "Asistana hava durumu, seyahat veya günlük planların hakkında soru sorabilirsin."
        } else {
            "Hesabındaki sohbetler senkronizasyon tamamlandığında burada görünür."
        }
    )
}


@Composable
internal fun AiHistoryDeletionNotice(deleting: Boolean, error: String?, onRetry: () -> Unit) {
    if (deleting) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Silme onayı bekleniyor…", color = HavamaniaTheme.colors.textPrimary)
    } else if (error != null) {
        Text(error, color = HavamaniaTheme.colors.textPrimary)
        TextButton(onClick = onRetry) { Text("Tekrar dene") }
    }
}
