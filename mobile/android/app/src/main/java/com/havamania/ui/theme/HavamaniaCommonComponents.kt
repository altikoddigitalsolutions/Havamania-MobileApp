package com.havamania.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Premium Standard Dialog
 */
@Composable
fun HavamaniaDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String? = null,
    confirmColor: Color = HavamaniaTheme.colors.accent,
    icon: ImageVector? = null,
    confirmEnabled: Boolean = true,
    dismissEnabled: Boolean = true,
    scrollableContent: Boolean = false,
    content: @Composable (() -> Unit)? = null
) {
    val themeColors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles

    MaterialTheme(colorScheme = dialogMaterialColorsFor(themeColors)) {
        AlertDialog(
            onDismissRequest = if (dismissEnabled) onDismissRequest else ({}),
            containerColor = themeColors.surface,
            titleContentColor = themeColors.textPrimary,
            textContentColor = themeColors.textSecondary,
            icon = icon?.let { { Icon(it, null, tint = confirmColor, modifier = Modifier.size(32.dp)) } },
            title = {
                Text(
                    text = title,
                    style = HavamaniaTheme.typography.cardTitle.copy(fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().then(
                        if (scrollableContent) Modifier.verticalScroll(rememberScrollState()) else Modifier
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (text.isNotBlank()) {
                        Text(
                            text = text,
                            style = HavamaniaTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (content != null) {
                        if (text.isNotBlank()) Spacer(Modifier.height(16.dp))
                        content()
                    }
                }
            },
            confirmButton = {
                HavamaniaPrimaryButton(
                    text = confirmText,
                    enabled = confirmEnabled,
                    onClick = onConfirm,
                    height = 44.dp,
                    fillMaxWidth = false,
                    modifier = Modifier.padding(horizontal = 8.dp),
                    containerColor = confirmColor.takeUnless { it == themeColors.accent }
                )
            },
            dismissButton = if (dismissText != null) {
                {
                    TextButton(
                        enabled = dismissEnabled,
                        onClick = onDismissRequest,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = themeActionColor(themeColors.textSecondary, themeColors.surface),
                            disabledContentColor = themeColors.textSecondary.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = dismissText,
                            style = HavamaniaTheme.typography.label,
                            letterSpacing = 1.sp
                        )
                    }
                }
            } else null,
            shape = RoundedCornerShape(themeStyles.radiusLarge)
        )
    }
}

/**
 * Premium Havamania Screen Wrapper
 */
@Composable
fun HavamaniaScreen(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable BoxScope.(PaddingValues) -> Unit
) {
    val colors = HavamaniaTheme.colors

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = snackbarHost,
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier.havamaniaScreenBackground()
        ) {
            val accentColor = colors.accent.copy(alpha = 0.15f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accentColor, Color.Transparent),
                                center = Offset(size.width * 0.9f, size.height * 0.1f),
                                radius = size.width * 0.6f
                            ),
                            center = Offset(size.width * 0.9f, size.height * 0.1f),
                            radius = size.width * 0.6f
                        )
                    }
            )

            this.content(paddingValues)
        }
    }
}

/**
 * Premium Glass Card
 */
@Composable
fun HavamaniaGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HavamaniaTheme.styles.cardCornerRadius,
    alpha: Float = 0.7f,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val parentCard = LocalHavamaniaCardDepth.current
    val colors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()
    val isPressed = isPressedState.value

    val windowSize = LocalWindowSize.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "pressScale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = if (parentCard > 0) Color.Transparent else colors.surface.copy(alpha = alpha),
        border = if (parentCard > 0) null else BorderStroke(
            width = themeStyles.cardBorderWidth,
            brush = Brush.verticalGradient(
                colors = listOf(colors.border, Color.Transparent)
            )
        ),
        shadowElevation = if (parentCard > 0) 0.dp else themeStyles.elevation / 2
    ) {
        CompositionLocalProvider(LocalHavamaniaCardDepth provides parentCard + 1) {
            Column(modifier = Modifier.padding(
                if (windowSize.isCompact) themeStyles.spacingMD else themeStyles.spacingLG
            ), content = content)
        }
    }
}

/**
 * Premium Button
 */
@Composable
fun HavamaniaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 56.dp,
    fillMaxWidth: Boolean = true,
    containerColor: Color? = null
) {
    val colors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()
    val isPressed = isPressedState.value

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !isLoading) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
        label = "buttonScale"
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed && !isLoading) 0.6f else 0.2f,
        label = "glow"
    )

    val gradientStops = containerColor?.let { listOf(it, it) }
        ?: colors.buttonGradient?.takeIf { it.isNotEmpty() } ?: listOf(colors.accent, colors.accent)
    val palette = remember(gradientStops, colors.onAccent) { themeButtonPalette(gradientStops, colors.onAccent) }
    val foreground = if (enabled) palette.content else colors.textSecondary
    val backgroundBrush = remember(enabled, isLoading, palette.stops, colors.surface) {
        if (enabled && !isLoading) Brush.linearGradient(palette.stops)
        else Brush.linearGradient(listOf(colors.surface.copy(alpha = 0.3f), colors.surface.copy(alpha = 0.3f)))
    }
    Surface(
        onClick = if (!isLoading) onClick else ({}),
        enabled = enabled && !isLoading,
        modifier = modifier
            .scale(scale)
            .semantics {
                role = Role.Button
                if (isLoading) {
                    contentDescription = text
                    stateDescription = "İşlem sürüyor"
                }
            }
            .heightIn(min = maxOf(height, 48.dp))
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .drawBehind {
                if (enabled && !isLoading) {
                    drawRoundRect(
                        color = colors.accent.copy(alpha = glowAlpha * 0.3f),
                        cornerRadius = CornerRadius(themeStyles.radiusSmall.toPx()),
                        size = size.copy(width = size.width + 4.dp.toPx(), height = size.height + 4.dp.toPx()),
                        topLeft = Offset(-2.dp.toPx(), -2.dp.toPx())
                    )
                }
            },
        shape = RoundedCornerShape(themeStyles.radiusSmall),
        color = Color.Transparent,
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
                .heightIn(min = maxOf(height, 48.dp))
                .background(backgroundBrush)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = colors.textPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    if (icon != null) {
                        Icon(icon, null, tint = foreground, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp,
                            color = foreground
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Premium Chip Style
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HavamaniaChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = HavamaniaTheme.colors

    val palette = themeButtonPalette(listOf(colors.accent), colors.onAccent)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp).semantics { this.selected = selected },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.stops.first() else Color.Transparent,
        contentColor = if (selected) palette.content else colors.textSecondary,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, if (selected) palette.stops.first() else colors.border)
    ) {
        Text(
            text = label,
            style = HavamaniaTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, background = Color.Transparent),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

/**
 * Premium TextField
 */
@Composable
fun HavamaniaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null
) {
    val colors = HavamaniaTheme.colors
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, colors.border.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
        label = placeholder.takeIf { it.isNotBlank() }?.let { label -> { Text(label, color = colors.textMuted) } },
        leadingIcon = leadingIcon?.let { { Icon(it, null, tint = colors.accent) } },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceGlass.copy(alpha = 0.5f),
            unfocusedContainerColor = colors.surfaceGlass.copy(alpha = 0.5f),
            disabledContainerColor = colors.surfaceGlass.copy(alpha = 0.5f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            cursorColor = colors.accent
        ),
        singleLine = true
    )
}

/**
 * Premium Toggle / Switch
 */
@Composable
fun HavamaniaToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = HavamaniaTheme.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onAccent,
            checkedTrackColor = colors.accent,
            uncheckedThumbColor = colors.textSecondary,
            uncheckedTrackColor = colors.surfaceGlass,
            uncheckedBorderColor = colors.border
        )
    )
}

/**
 * Section Label
 */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = HavamaniaTheme.typography.sectionTitle,
        modifier = modifier.padding(bottom = 8.dp)
    )
}

/**
 * Small Detail Card (e.g., Moon Phase, Sunrise etc.)
 */
@Composable
fun DetailSmallCard(
    label: String,
    value: String,
    emoji: String,
    modifier: Modifier = Modifier
) {
    val themeColors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = themeColors.surfaceGlass.copy(alpha = 0.5f)
        ),
        border = BorderStroke(themeStyles.cardBorderWidth, themeColors.border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.textSecondary.copy(alpha = 0.6f)
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = themeColors.textPrimary
                )
            )
        }
    }
}

/**
 * Premium Error Info Card
 */
@Composable
fun HavamaniaErrorCard(
    message: String,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {}
) {
    val themeColors = HavamaniaTheme.colors

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        color = themeColors.error.copy(alpha = 0.1f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, themeColors.error.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = themeColors.error,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = themeColors.error,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Kapat",
                    tint = themeColors.error.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Premium Top Bar
 */
@Composable
fun HavamaniaTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = HavamaniaTheme.colors
    val responsive = LocalResponsiveValues.current
    val largeText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    @Composable fun Back() {
        Box(Modifier.widthIn(min = 48.dp)) {
            if (onBack != null) IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri", tint = colors.textPrimary)
            }
        }
    }
    @Composable fun Title(modifier: Modifier) {
        if (title.isNotEmpty()) Text(title,
            style = HavamaniaTheme.typography.label.copy(letterSpacing = 1.sp,
                fontWeight = FontWeight.Black, fontSize = (responsive.headerFontSize.value * 0.6f).sp),
            color = colors.textPrimary, modifier = modifier,
            textAlign = TextAlign.Center)
    }
    val frame = Modifier.fillMaxWidth().statusBarsPadding()
        .padding(horizontal = responsive.pagePadding, vertical = 8.dp)
    if (largeText && title.isNotEmpty()) {
        Column(frame) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Back(); Spacer(Modifier.weight(1f)); actions()
            }
            Title(Modifier.fillMaxWidth().padding(top = 8.dp))
        }
    } else {
        Row(frame, verticalAlignment = Alignment.CenterVertically) {
            Back()
            Title(Modifier.weight(1f).padding(horizontal = 8.dp))
            Row(Modifier.widthIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End, content = actions)
        }
    }
}

@Composable
fun HavamaniaLoading(
    modifier: Modifier = Modifier,
    text: String? = "Yükleniyor..."
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = HavamaniaTheme.colors.accent,
            strokeWidth = 3.dp,
            modifier = Modifier.size(48.dp)
        )
        if (text != null) {
            Spacer(Modifier.height(HavamaniaTheme.styles.spacingMD))
            Text(
                text = text,
                style = HavamaniaTheme.typography.bodyMedium,
                color = HavamaniaTheme.colors.textSecondary
            )
        }
    }
}

/**
 * Standardized Empty State
 */
@Composable
fun HavamaniaEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(HavamaniaTheme.styles.spacingXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = HavamaniaTheme.colors.accent.copy(alpha = 0.1f),
            shape = CircleShape,
            modifier = Modifier.size(100.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = HavamaniaTheme.colors.accent.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        Spacer(Modifier.height(HavamaniaTheme.styles.spacingLG))
        Text(
            text = title,
            style = HavamaniaTheme.typography.cardTitle.copy(fontWeight = FontWeight.Black),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(HavamaniaTheme.styles.spacingSM))
        Text(
            text = description,
            style = HavamaniaTheme.typography.bodyMedium,
            color = HavamaniaTheme.colors.textSecondary,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(Modifier.height(HavamaniaTheme.styles.spacingLG))
            action()
        }
    }
}

/**
 * Standardized Error State
 */
@Composable
fun HavamaniaErrorState(
    title: String = "Bir Hata Oluştu",
    description: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(HavamaniaTheme.styles.spacingXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = HavamaniaTheme.colors.error.copy(alpha = 0.6f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(HavamaniaTheme.styles.spacingLG))
        Text(
            text = title,
            style = HavamaniaTheme.typography.cardTitle.copy(fontWeight = FontWeight.Black),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(HavamaniaTheme.styles.spacingSM))
        Text(
            text = description,
            style = HavamaniaTheme.typography.bodyMedium,
            color = HavamaniaTheme.colors.textMuted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(HavamaniaTheme.styles.spacingLG))
        HavamaniaPrimaryButton(
            text = "TEKRAR DENE",
            onClick = onRetry,
            modifier = Modifier.widthIn(min = 200.dp)
        )
    }
}

/**
 * Premium Info Banner
 */
@Composable
fun HavamaniaInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Info,
    backgroundColor: Color = HavamaniaTheme.colors.accent.copy(alpha = 0.08f),
    contentColor: Color = HavamaniaTheme.colors.accent
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(HavamaniaTheme.styles.radiusMedium),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.15f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(HavamaniaTheme.styles.spacingMD),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(HavamaniaTheme.styles.spacingSM))
            Text(
                text = text,
                style = HavamaniaTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = HavamaniaTheme.colors.textPrimary
            )
        }
    }
}

/**
 * Standardized Card Component
 */
internal val LocalHavamaniaCardDepth = staticCompositionLocalOf { 0 }

@Composable
fun HavamaniaCard(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(HavamaniaTheme.styles.cardCornerRadius),
    backgroundColor: Color = HavamaniaTheme.colors.cardBackground,
    borderColor: Color = HavamaniaTheme.colors.cardBorder,
    elevation: Dp = HavamaniaTheme.styles.elevation,
    padding: Dp = HavamaniaTheme.styles.spacingMD,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val parentCard = LocalHavamaniaCardDepth.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.98f else 1f,
        label = "cardScale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ) else Modifier
            ),
        shape = shape,
        color = if (parentCard > 0) Color.Transparent else backgroundColor,
        border = if (parentCard > 0) null else BorderStroke(HavamaniaTheme.styles.cardBorderWidth, borderColor),
        shadowElevation = if (parentCard > 0) 0.dp else elevation / 2
    ) {
        CompositionLocalProvider(LocalHavamaniaCardDepth provides parentCard + 1) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    }
}

/**
 * Standardized Secondary Button
 */
@Composable
fun HavamaniaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 56.dp,
    fillMaxWidth: Boolean = true
) {
    val colors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()
    val isPressed = isPressedState.value

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !isLoading) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 600f),
        label = "buttonScale"
    )

    Surface(
        onClick = if (!isLoading) onClick else ({}),
        enabled = enabled && !isLoading,
        modifier = modifier
            .scale(scale)
            .semantics {
                role = Role.Button
                if (isLoading) { contentDescription = text; stateDescription = "İşlem sürüyor" }
            }
            .heightIn(min = maxOf(height, 48.dp))
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier),
        shape = RoundedCornerShape(themeStyles.radiusSmall),
        color = colors.surface.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.4f)),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
                .heightIn(min = maxOf(height, 48.dp))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = colors.textPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (icon != null) {
                        Icon(icon, null, tint = if (enabled) colors.textPrimary else colors.textSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = HavamaniaTheme.typography.button.copy(color = if (enabled) colors.textPrimary else colors.textSecondary),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
