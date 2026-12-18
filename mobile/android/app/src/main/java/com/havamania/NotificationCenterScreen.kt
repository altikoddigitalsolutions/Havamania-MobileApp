package com.havamania

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.havamania.ui.theme.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.havamania.ui.theme.HavamaniaDialog
import com.havamania.ui.theme.HavamaniaTheme
import com.havamania.ui.theme.HavamaniaTopBar
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(
    onBack: () -> Unit,
    onOpenNotification: (String?) -> Boolean,
    viewModel: NotificationViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val themeColors = HavamaniaTheme.colors
    val lifecycleOwner = LocalLifecycleOwner.current
    var clockMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                clockMillis = System.currentTimeMillis()
                kotlinx.coroutines.delay(60_000)
            }
        }
    }
    var deleteAllOwner by remember(state.owner) { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(actionError) {
        actionError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissActionError()
        }
    }

    // To prevent double clicks/crashes during rapid navigation
    val processingIds = remember { mutableStateListOf<String>() }

    val handleNotificationClick = remember(onOpenNotification, viewModel) {
        click@{ notification: NotificationItem ->
            if (!viewModel.canOpenNotification(notification)) return@click
            if (!processingIds.contains(notification.id)) {
                processingIds.add(notification.id)
                try {
                    openNotificationAndMarkRead(notification, onOpenNotification, viewModel::markAsRead)
                } finally {
                    // Small delay to prevent instant re-clicks
                    scope.launch {
                        kotlinx.coroutines.delay(500)
                        processingIds.remove(notification.id)
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.ensureSeeded()
    }

    deleteAllOwner?.let { owner ->
        HavamaniaDialog(
            onDismissRequest = { deleteAllOwner = null },
            title = "Tüm bildirimler silinsin mi?",
            text = "Tüm bildirimler kalıcı olarak silinecektir. Bu işlem geri alınamaz.",
            confirmText = "Sil",
            confirmColor = themeColors.error,
            icon = Icons.Rounded.DeleteForever,
            onConfirm = {
                deleteAllOwner = null
                viewModel.deleteAllNotifications(owner) { success ->
                    scope.launch {
                        snackbarHostState.showSnackbar(if (success) "Tüm bildirimler silindi." else "Bildirimler silinemedi. Lütfen tekrar deneyin.")
                    }
                }
            }
        )
    }

    HavamaniaScreen(
        topBar = {
            HavamaniaTopBar(
                title = if (state.isSelectionMode) "${state.selectedIds.size} SEÇİLDİ" else "BİLDİRİM MERKEZİ",
                onBack = {
                    if (state.isSelectionMode) viewModel.clearSelection() else onBack()
                },
                actions = {
                    if (state.isSelectionMode) {
                        val selection = state
                        NotificationSelectAllButton(selection) { viewModel.selectAll(selection.owner) }
                        IconButton(onClick = { viewModel.markSelectedAsRead(selection) }) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Seçilenleri Okundu Yap", tint = themeColors.accent)
                        }
                        IconButton(onClick = { viewModel.deleteSelected(selection) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Seçilenleri Sil", tint = themeColors.error)
                        }
                    } else {
                        if (state.notifications.isNotEmpty()) {
                            val owner = state.owner
                            IconButton(
                                onClick = { deleteAllOwner = owner }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Tüm Bildirimleri Sil",
                                    tint = themeColors.error
                                )
                            }
                            IconButton(onClick = { viewModel.markAllAsRead(owner) }) {
                                Icon(Icons.Rounded.DoneAll, contentDescription = "Tümünü Okundu Yap", tint = themeColors.accent)
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NotificationFilterRow(
                activeFilter = state.activeFilter,
                onFilterChange = { viewModel.setFilter(it) }
            )

            if (state.loadFailed) {
                val owner = state.owner
                NotificationLoadError { viewModel.retryLoad(owner) }
            } else if (state.isLoading && state.notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = themeColors.accent)
                }
            } else {
                val visibleNotifications = state.filteredNotifications
                val filteredList = remember(visibleNotifications) {
                    notificationDisplayOrder(visibleNotifications)
                }

                if (filteredList.isEmpty()) {
                    EmptyNotificationState(
                        hasNotifications = state.notifications.isNotEmpty(),
                        onResetFilter = { viewModel.setFilter(NotificationFilter.ALL) }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredList, key = { it.id }) { notification ->
                            val isSelected = state.selectedIds.contains(notification.id)

                            SwipeableNotificationItem(
                                notification = notification,
                                clockMillis = clockMillis,
                                isSelected = isSelected,
                                isSelectionMode = state.isSelectionMode,
                                onClick = { handleNotificationClick(notification) },
                                onLongClick = { viewModel.toggleSelection(notification) },
                                onDelete = { viewModel.deleteNotification(notification) },
                                onToggleRead = { viewModel.toggleReadStatus(notification) },
                                onToggleSelection = { viewModel.toggleSelection(notification) },
                                onNavigateToDetail = { screen, params ->
                                    handleNotificationClick(notification)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeableNotificationItem(
    notification: NotificationItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleRead: () -> Unit,
    onToggleSelection: () -> Unit,
    onNavigateToDetail: (String, Map<String, String>?) -> Unit,
    clockMillis: Long = System.currentTimeMillis()
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val offsetX = remember { Animatable(0f) }

    val maxOffsetPx = with(density) { 112.dp.toPx() }
    val thresholdPx = with(density) { 80.dp.toPx() }

    val themeColors = HavamaniaTheme.colors

    val readActionBg = if (themeColors.isDark) {
        Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFE7F0FF), Color(0xFFC9DAFF)))
    }
    val readTextColor = if (themeColors.isDark) Color.White else Color(0xFF2457D6)

    val deleteActionBg = if (themeColors.isDark) {
        Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFFFE8EA), Color(0xFFFFD1D6)))
    }
    val deleteTextColor = if (themeColors.isDark) Color.White else Color(0xFFD93445)

    LaunchedEffect(notification.id) {
        offsetX.snapTo(0f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Box(modifier = Modifier.matchParentSize()) {
            if (offsetX.value > 8f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(108.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(readActionBg)
                        .clickable {
                            scope.launch {
                                offsetX.animateTo(0f)
                                onToggleRead()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            if (notification.isRead) Icons.Rounded.MarkEmailUnread else Icons.Rounded.MarkEmailRead,
                            null,
                            tint = readTextColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (notification.isRead) "Okunmadı" else "Okundu",
                            color = readTextColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (offsetX.value < -8f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(108.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(deleteActionBg)
                        .clickable {
                            scope.launch {
                                offsetX.animateTo(0f)
                                onDelete()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Delete, null, tint = deleteTextColor, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Sil",
                            color = deleteTextColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .semantics {
                    val readStatus = if (notification.isRead) "Okundu" else "Okunmadı"
                    stateDescription = if (isSelectionMode) {
                        "${if (isSelected) "Seçili" else "Seçili değil"}, $readStatus"
                    } else readStatus
                    customActions = if (isSelectionMode) emptyList() else listOf(
                        CustomAccessibilityAction(if (notification.isRead) "Okunmadı olarak işaretle" else "Okundu olarak işaretle") {
                            onToggleRead(); true
                        },
                        CustomAccessibilityAction("Bildirimi sil") { onDelete(); true },
                        CustomAccessibilityAction("Bildirimi seç") { onToggleSelection(); true }
                    )
                }
                .pointerInput(notification.id, isSelectionMode) {
                    if (!isSelectionMode) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    val newOffset = (offsetX.value + dragAmount).coerceIn(-maxOffsetPx, maxOffsetPx)
                                    offsetX.snapTo(newOffset)
                                }
                            },
                            onDragEnd = {
                                scope.launch {
                                    val target = when {
                                        offsetX.value >= thresholdPx -> maxOffsetPx
                                        offsetX.value <= -thresholdPx -> -maxOffsetPx
                                        else -> 0f
                                    }
                                    offsetX.animateTo(target)
                                }
                            }
                        )
                    }
                }
                .combinedClickable(
                    onClickLabel = when {
                        isSelectionMode && isSelected -> "Bildirim seçimini kaldır"
                        isSelectionMode -> "Bildirimi seç"
                        else -> null
                    },
                    onClick = {
                        if (offsetX.value != 0f) {
                            scope.launch { offsetX.animateTo(0f) }
                        } else {
                            if (isSelectionMode) onToggleSelection() else onClick()
                        }
                    },
                    onLongClick = { if (offsetX.value == 0f) onLongClick() }
                )
        ) {
            NotificationCard(
                notification = notification,
                clockMillis = clockMillis,
                isSelected = isSelected,
                isSelectionMode = isSelectionMode,
                onToggleSelection = onToggleSelection,
                onNavigateToDetail = onNavigateToDetail
            )
        }
    }
}

@Composable
fun NotificationCard(
    notification: NotificationItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onToggleSelection: () -> Unit,
    onNavigateToDetail: (String, Map<String, String>?) -> Unit,
    clockMillis: Long = System.currentTimeMillis()
) {
    val themeColors = HavamaniaTheme.colors

    val timeStr = remember(notification.createdAt, clockMillis) {
        NotificationDateFormatter.formatCreatedAt(notification.createdAt, java.time.Instant.ofEpochMilli(clockMillis))
    }

    val eventTimeStr = remember(notification.eventAt) {
        notification.eventAt?.let { NotificationDateFormatter.formatEventTime(it) }
    }

    val cardBgColor = if (isSelected) {
        themeColors.accent.copy(alpha = 0.15f)
    } else if (notification.isRead) {
        themeColors.surface.copy(alpha = if (themeColors.isDark) 0.5f else 0.7f)
    } else {
        themeColors.surface.copy(alpha = if (themeColors.isDark) 0.7f else 0.9f)
    }

    val cardBorderColor = if (isSelected) {
        themeColors.accent
    } else if (notification.isRead) {
        themeColors.border.copy(alpha = 0.1f)
    } else {
        themeColors.accent.copy(alpha = 0.2f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = cardBgColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, cardBorderColor),
        shadowElevation = if (notification.isRead) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            val iconBgColor = when (notification.category) {
                NotificationCategory.TRAVEL -> Color(0xFF6366F1)
                NotificationCategory.RAIN -> Color(0xFF3B82F6)
                NotificationCategory.UV -> Color(0xFFF59E0B)
                NotificationCategory.WARNING -> Color(0xFFEF4444)
                NotificationCategory.SUMMARY -> Color(0xFF10B981)
                NotificationCategory.UPDATE -> Color(0xFF8B5CF6)
                else -> themeColors.accent
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBgColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = notification.category.getIcon(),
                    contentDescription = null,
                    tint = iconBgColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = notification.getSafeTitle(),
                            style = HavamaniaTheme.typography.label.copy(
                                fontWeight = if (notification.isRead) FontWeight.Bold else FontWeight.Black,
                                fontSize = 13.sp,
                                letterSpacing = 0.1.sp
                            ),
                            color = themeColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(text = timeStr, style = HavamaniaTheme.typography.caption.copy(fontSize = 10.sp), color = themeColors.textMuted)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = displayWindUnits(notification.getSafeMessage(), LocalWindUnit.current),
                        style = HavamaniaTheme.typography.bodyMedium.copy(lineHeight = 18.sp, fontSize = 13.sp),
                        color = if (notification.isRead) themeColors.textSecondary.copy(alpha = 0.7f) else themeColors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (eventTimeStr != null && eventTimeStr.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, null, tint = themeColors.accent.copy(alpha = 0.6f), modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = eventTimeStr,
                                style = HavamaniaTheme.typography.caption.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                color = themeColors.accent.copy(alpha = 0.7f)
                            )
                        }
                    }

                    if (notification.actionLabel != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            onClick = { onNavigateToDetail("", null) },
                            shape = CircleShape,
                            color = themeColors.accent.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, themeColors.accent.copy(alpha = 0.15f))
                        ) {
                            Text(
                                text = notification.actionLabel,
                                style = HavamaniaTheme.typography.caption.copy(fontWeight = FontWeight.Black, letterSpacing = 0.5.sp, fontSize = 10.sp),
                                color = themeColors.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
            }

            if (isSelectionMode) {
                Spacer(modifier = Modifier.width(12.dp))
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelection() },
                    colors = CheckboxDefaults.colors(checkedColor = themeColors.accent)
                )
            } else if (!notification.isRead) {
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(themeColors.accent, themeColors.accent.copy(alpha = 0.6f))))
                        .border(1.5.dp, themeColors.surface, CircleShape)
                )
            }
        }
    }
}

@Composable
fun NotificationFilterRow(
    activeFilter: NotificationFilter,
    onFilterChange: (NotificationFilter) -> Unit
) {
    val filters = remember { NotificationFilter.entries }
    val themeColors = HavamaniaTheme.colors

    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(filters) { filter ->
            val label = when (filter) {
                NotificationFilter.ALL -> "Tümü"
                NotificationFilter.UNREAD -> "Okunmamış"
                NotificationFilter.TRAVEL -> "Seyahat"
                NotificationFilter.RAIN -> "Yağmur"
                NotificationFilter.UV -> "UV"
                NotificationFilter.WARNING -> "Uyarı"
                NotificationFilter.SUMMARY -> "Özet"
                NotificationFilter.UPDATE -> "Güncelleme"
                NotificationFilter.GENERAL -> "Genel"
                NotificationFilter.SYSTEM -> "Sistem"
            }
            FilterChip(isSelected = activeFilter == filter, label = label, onClick = { onFilterChange(filter) })
        }
    }
}

@Composable
fun FilterChip(isSelected: Boolean, label: String, onClick: () -> Unit) {
    val themeColors = HavamaniaTheme.colors
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) themeColors.accent else themeColors.surface.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (isSelected) themeColors.accent else themeColors.border.copy(alpha = 0.1f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = HavamaniaTheme.typography.caption.copy(
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = if (isSelected) themeColors.onAccent else themeColors.textPrimary
        )
    }
}

@Composable
internal fun NotificationSelectAllButton(selection: NotificationUiState, onClick: () -> Unit) {
    val allSelected = selection.filteredNotifications.isNotEmpty() &&
        selection.filteredNotifications.all { it.id in selection.selectedIds }
    IconButton(onClick = onClick) {
        Icon(
            if (allSelected) Icons.Rounded.Close else Icons.Rounded.SelectAll,
            contentDescription = if (allSelected) "Seçimi kaldır" else "Tümünü seç",
            tint = HavamaniaTheme.colors.textPrimary
        )
    }
}

@Composable
internal fun NotificationLoadError(onRetry: () -> Unit) {
    HavamaniaErrorState(
        title = "Bildirimler yüklenemedi",
        description = "Bildirim listesi cihazdan okunamadı.",
        onRetry = onRetry
    )
}

@Composable
fun EmptyNotificationState(hasNotifications: Boolean, onResetFilter: () -> Unit) {
    val themeColors = HavamaniaTheme.colors
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(100.dp).background(themeColors.accent.copy(alpha = 0.05f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = themeColors.accent.copy(alpha = 0.4f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = if (hasNotifications) "Bu filtrede bildirim yok" else "Henüz bildirim yok",
            style = HavamaniaTheme.typography.cardTitle.copy(fontWeight = FontWeight.Black),
            color = themeColors.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (hasNotifications) "Tüm bildirimleri görmek için filtreyi temizle."
                else "Yeni bildirimler burada görünecek.",
            style = HavamaniaTheme.typography.bodySmall,
            color = themeColors.textSecondary,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )
        if (hasNotifications) {
            Spacer(modifier = Modifier.height(32.dp))
            HavamaniaPrimaryButton(
                text = "Filtreyi temizle",
                onClick = onResetFilter,
                height = 48.dp
            )
        }
    }
}
