package com.havamania.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.havamania.WeatherViewModel
import com.havamania.WeatherUiState

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W200,
        fontSize = 96.sp,
        letterSpacing = (-4).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        letterSpacing = 0.15.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Black,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 1.sp
    )
)

@Composable
fun HavamaniaTheme(
    themeViewModel: ThemeViewModel = viewModel(),
    weatherViewModel: WeatherViewModel = viewModel(),
    content: @Composable () -> Unit
) {
    val currentThemeSelection by themeViewModel.currentTheme.collectAsState()
    val windUnit by themeViewModel.windUnit.collectAsState()

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var currentDate by remember { mutableStateOf(java.time.LocalDate.now()) }
    LaunchedEffect(currentThemeSelection, lifecycleOwner) {
        if (currentThemeSelection == AppTheme.AUTO) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
                com.havamania.calendarDateChanges().collect { currentDate = it }
            }
        }
    }
    val finalTheme = resolveThemeSelection(currentThemeSelection, currentDate)

    // Get base colors from factory
    val targetColors = ThemeFactory.createColors(finalTheme)

    // Premium Color Animations
    val animatedAccent = animateThemeColor(targetColors.accent)
    val animatedOnAccent = animateThemeColor(targetColors.onAccent)
    val animatedBackground = animateThemeColor(targetColors.background)
    val animatedSurface = animateThemeColor(targetColors.surface)
    val animatedSurfaceGlass = animateThemeColor(targetColors.surfaceGlass)
    val animatedTextPrimary = animateThemeColor(targetColors.textPrimary)
    val animatedTextSecondary = animateThemeColor(targetColors.textSecondary)
    val animatedTextMuted = animateThemeColor(targetColors.textMuted)
    val animatedBorder = animateThemeColor(targetColors.border)
    val animatedDivider = animateThemeColor(targetColors.divider)
    val animatedGlow = animateThemeColor(targetColors.glow)
    val animatedError = animateThemeColor(targetColors.error)
    val animatedSuccess = animateThemeColor(targetColors.success)
    val animatedWarning = animateThemeColor(targetColors.warning)

    // Manual animation for lists to avoid Composable in map issues
    val animatedGradientPrimary = listOf(
        animateThemeColor(targetColors.gradientPrimary[0]),
        animateThemeColor(targetColors.gradientPrimary.last())
    )
    val animatedGradientSecondary = listOf(
        animateThemeColor(targetColors.gradientSecondary[0]),
        animateThemeColor(targetColors.gradientSecondary.last())
    )

    val animatedColors = HavamaniaColors(
        gradientPrimary = animatedGradientPrimary,
        gradientSecondary = animatedGradientSecondary,
        accent = animatedAccent,
        onAccent = animatedOnAccent,
        background = animatedBackground,
        surface = animatedSurface,
        surfaceGlass = animatedSurfaceGlass,
        textPrimary = animatedTextPrimary,
        textSecondary = animatedTextSecondary,
        textMuted = animatedTextMuted,
        border = animatedBorder,
        divider = animatedDivider,
        glow = animatedGlow,
        error = animatedError,
        success = animatedSuccess,
        warning = animatedWarning,
        isDark = targetColors.isDark,
        weatherClear = animateThemeColor(targetColors.weatherClear),
        weatherCloudy = animateThemeColor(targetColors.weatherCloudy),
        weatherRain = animateThemeColor(targetColors.weatherRain),
        weatherSnow = animateThemeColor(targetColors.weatherSnow),
        weatherStorm = animateThemeColor(targetColors.weatherStorm),
        weatherFog = animateThemeColor(targetColors.weatherFog),
        cardBackground = animateThemeColor(targetColors.cardBackground),
        cardBorder = animateThemeColor(targetColors.cardBorder),
        buttonPrimary = animateThemeColor(targetColors.buttonPrimary),
        buttonSecondary = animateThemeColor(targetColors.buttonSecondary),
        info = animateThemeColor(targetColors.info)
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val context = view.context
            val activity = if (context is Activity) context
                          else if (context is android.content.ContextWrapper) context.baseContext as? Activity
                          else null

            activity?.window?.let { window ->
                window.statusBarColor = animatedColors.gradientPrimary[0].toArgb()
                window.navigationBarColor = animatedColors.gradientPrimary.last().toArgb()

                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !animatedColors.isDark
                insetsController.isAppearanceLightNavigationBars = !animatedColors.isDark
            }
        }
    }

    CompositionLocalProvider(
        com.havamania.LocalWindUnit provides windUnit,
        LocalHavamaniaColors provides animatedColors,
        LocalHavamaniaTypography provides ThemeFactory.createTypography(animatedColors),
        LocalHavamaniaElevation provides HavamaniaElevation(),
        LocalHavamaniaStyles provides HavamaniaStyles()
    ) {
        ProvideResponsiveLayout {
            MaterialTheme(
                colorScheme = ThemeManager.getColorScheme(finalTheme),
                typography = AppTypography,
                content = content
            )
        }
    }
}

@Composable
private fun animateThemeColor(target: Color): Color {
    return animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 800),
        label = "theme_color"
    ).value
}
