package com.havamania

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.havamania.*
import com.havamania.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToCities: () -> Unit = {},
    onNavigateToSmartAlerts: () -> Unit = {},
    themeViewModel: ThemeViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    cacheViewModel: SettingsCacheViewModel = viewModel()
) {
    val consentViewModel: AssistantConsentSettingsViewModel = viewModel()
    val consentState by consentViewModel.consent.state.collectAsStateWithLifecycle()
    val cacheState by cacheViewModel.clearer.state.collectAsStateWithLifecycle()
    val settingsIssue by themeViewModel.settingsIssue.collectAsStateWithLifecycle()
    SettingsIssueDialog(settingsIssue, themeViewModel::dismissSettingsIssue, themeViewModel::loadSettings)
    if (consentState.document != null || consentState.busy || consentState.retry != null)
        AssistantConsentForegroundCheck(consentViewModel.consent)
    AssistantConsentDialog(consentState, consentViewModel.consent::save, consentViewModel.consent::revoke,
        consentViewModel.consent::retry, consentViewModel.consent::dismiss)
    val scrollState = rememberScrollState()
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val systemNotificationsAllowed by rememberSystemNotificationAccess()

    val openLegal = { url: String ->
        try {
            uriHandler.openUri(url)
        } catch (e: Exception) {
            Toast.makeText(context, "Tarayıcı açılamadı: $url", Toast.LENGTH_SHORT).show()
        }
    }

    val currentTheme by themeViewModel.currentTheme.collectAsState()
    val tempUnit by themeViewModel.tempUnit.collectAsState()
    val windUnit by themeViewModel.windUnit.collectAsState()
    val language by themeViewModel.language.collectAsState()
    val assistantTone by themeViewModel.assistantTone.collectAsState()

    val notificationsEnabled: Boolean by themeViewModel.notificationsEnabled.collectAsStateWithLifecycle(initialValue = true)
    val defaultCity: com.havamania.GeocodingResultDto? by themeViewModel.defaultCity.collectAsStateWithLifecycle(initialValue = null)
    val locationMode: LocationMode by themeViewModel.locationMode.collectAsStateWithLifecycle(initialValue = LocationMode.MANUAL)
    val isPremium: Boolean by themeViewModel.isPremium.collectAsStateWithLifecycle(initialValue = false)

    val themeColors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles
    val responsive = LocalResponsiveValues.current
    val windowSize = LocalWindowSize.current

    val owner by themeViewModel.activeUid.collectAsStateWithLifecycle()
    val dialogs = rememberSettingsDialogs(owner)
    var showWindDialog by dialogs.wind
    if (showWindDialog) WindUnitSelectionDialog(windUnit, themeViewModel::setWindUnit) { showWindDialog = false }
    var showThemeSheet by dialogs.theme
    var showLanguageDialog by dialogs.language
    var showToneDialog by dialogs.tone
    var showDeleteDialog by dialogs.delete
    var showLogoutDialog by dialogs.logout
    var showComingSoonDialog by dialogs.comingSoon
    var comingSoonTitle by dialogs.title

    val scope = rememberCoroutineScope()

    HavamaniaScreen(
        topBar = {
            HavamaniaTopBar(
                title = "AYARLAR",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(themeStyles.pagePadding)
                .then(
                    if (windowSize.isTablet || windowSize.isLargeTablet)
                        Modifier.widthIn(max = responsive.maxContentWidth).align(Alignment.TopCenter)
                    else Modifier.fillMaxWidth()
                )
        ) {
            // 1. Profil & Hesap
            SettingsGroupLabel("HESAP")
            SettingsCard {
                SettingsNavRow("Profili Düzenle", "Kişisel bilgiler ve biyografi", Icons.Rounded.AccountCircle) {
                    onNavigateToEditProfile()
                }
                SettingsDivider()
                SettingsNavRow("Kayıtlı Şehirler", "Konum tercihlerinizi yönetin", Icons.Rounded.Map) {
                    onNavigateToCities()
                }
            }

            Spacer(modifier = Modifier.height(themeStyles.spacingLG))

            // 2. Kişiselleştirme
            SettingsGroupLabel("KİŞİSELLEŞTİRME")
            SettingsCard {
                SettingsClickRow("Görünüm", currentTheme.title, Icons.Rounded.Palette) {
                    showThemeSheet = true
                }
                SettingsDivider()
                SettingsClickRow("Asistan Üslubu", assistantTone.title, Icons.Rounded.AutoAwesome) {
                    showToneDialog = true
                }
                SettingsDivider()
                SettingsNavRow("Akıllı Uyarılar", "İlgi alanlarına göre bildirimler", Icons.Rounded.NotificationsActive) {
                    onNavigateToSmartAlerts()
                }
            }

            Spacer(modifier = Modifier.height(themeStyles.spacingLG))

            // 3. Genel
            SettingsGroupLabel("GENEL")
            SettingsCard {
                SettingsClickRow("Dil", AppLanguageSupport.displayName(language), Icons.Rounded.Language) {
                    showLanguageDialog = true
                }
                SettingsDivider()
                SettingsClickRow("Sıcaklık birimi", if (tempUnit == TemperatureUnit.CELSIUS) "°C" else "°F", Icons.Rounded.Thermostat) {
                    themeViewModel.setTempUnit(if (tempUnit == TemperatureUnit.CELSIUS) TemperatureUnit.FAHRENHEIT else TemperatureUnit.CELSIUS)
                }
                SettingsDivider()
                SettingsClickRow("Rüzgâr birimi", "${windUnit.title} (${windUnit.symbol})", Icons.Rounded.Air) { showWindDialog = true }
                SettingsDivider()
                NotificationSettingsSection(notificationsEnabled, systemNotificationsAllowed,
                    themeViewModel::setNotificationsEnabled) {
                    if (!openSystemNotificationSettings(context))
                        Toast.makeText(context, "Android ayarları açılamadı.", Toast.LENGTH_SHORT).show()
                }
            }

            Spacer(modifier = Modifier.height(themeStyles.spacingLG))

            // 4. Premium
            SettingsGroupLabel("HAVAMANİA PREMIUM")
            PremiumSettingsCard(
                isPremium = isPremium,
                onClick = {
                    if (!isPremium) {
                        comingSoonTitle = "Havamania Premium yakında tüm özellikleri ile hizmetinizde olacak."
                        showComingSoonDialog = true
                    }
                }
            )

            Spacer(modifier = Modifier.height(themeStyles.spacingLG))

            // 5. Destek & Yasal
            SettingsGroupLabel("DESTEK VE YASAL")
            SettingsCard {
                SettingsNavRow("Asistan izinleri", null, Icons.Rounded.PrivacyTip) {
                    consentViewModel.consent.open()
                }
                SettingsDivider()
                SettingsNavRow("KVKK Aydınlatma Metni", null, Icons.Rounded.Gavel) {
                    openLegal(LegalUrls.KVKK)
                }
                SettingsDivider()
                SettingsNavRow("Gizlilik Politikası", null, Icons.Rounded.PrivacyTip) {
                    openLegal(LegalUrls.PRIVACY_POLICY)
                }
                SettingsDivider()
                SettingsNavRow("Kullanım Koşulları", null, Icons.Rounded.Description) {
                    openLegal(LegalUrls.TERMS_OF_USE)
                }
                SettingsDivider()
                WeatherCacheSettingsAction(cacheState, cacheViewModel::clearWeatherCache, cacheViewModel.clearer::dismiss)
            }

            Spacer(modifier = Modifier.height(themeStyles.spacingLG))

            // 6. Hesap Yönetimi
            SettingsGroupLabel("HESAP YÖNETİMİ")
            SettingsCard {
                SettingsClickRow("Çıkış Yap", null, Icons.Rounded.Logout, contentColor = themeColors.textPrimary) {
                    showLogoutDialog = true
                }
                SettingsDivider()
                SettingsClickRow(
                    title = "Hesabımı Sil",
                    value = "Tüm veriler kalıcı olarak silinir",
                    icon = Icons.Rounded.DeleteForever,
                    contentColor = themeColors.error,
                    isVertical = true
                ) {
                    showDeleteDialog = true
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            val appVersion = BuildConfig.VERSION_NAME
            val context = LocalContext.current
            val logoResId = context.resources.getIdentifier("havamania_logo_clean", "drawable", context.packageName)

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().alpha(0.5f)) {
                if (logoResId != 0) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = logoResId),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Text(
                    text = "Havamania v$appVersion",
                    style = HavamaniaTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                    color = themeColors.textMuted
                )
                Text(
                    text = "Teknoloji partneri: Altıkod Digital Solutions",
                    style = HavamaniaTheme.typography.caption.copy(fontSize = 8.sp),
                    color = themeColors.textMuted
                )

                Spacer(Modifier.height(8.dp))

            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showThemeSheet) {
        ThemeSelectionDialog(
            currentTheme = currentTheme,
            onThemeSelected = { themeViewModel.setTheme(it); showThemeSheet = false },
            onDismiss = { showThemeSheet = false }
        )
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = language,
            onLanguageSelected = { themeViewModel.setLanguage(it); showLanguageDialog = false },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showToneDialog) {
        ToneSelectionDialog(
            currentTone = assistantTone,
            onToneSelected = { themeViewModel.setAssistantTone(it); showToneDialog = false },
            onDismiss = { showToneDialog = false }
        )
    }

    if (showLogoutDialog) {
        HavamaniaDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = "Çıkış Yap?",
            text = "Hesabınızdan çıkış yapmak istediğinize emin misiniz?",
            confirmText = "Çıkış Yap",
            dismissText = "İptal",
            onConfirm = {
                if (owner != null && authViewModel.currentUser?.uid == owner) authViewModel.signOut()
                showLogoutDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        val deletionManager = remember { AccountDeletionManager.getInstance(context.applicationContext as android.app.Application) }
        val deletionState by deletionManager.state.collectAsState()
        AccountDeleteDialog(
            busy = deletionState.busy,
            error = deletionState.message,
            onDismiss = { showDeleteDialog = false },
            onConfirm = { password ->
                if (owner == null || authViewModel.currentUser?.uid != owner) {
                    showDeleteDialog = false
                } else authViewModel.deleteAccount(password = password, onComplete = { success, _ ->
                    if (success) {
                        showDeleteDialog = false
                    }
                })
            }
        )
    }

    if (showComingSoonDialog) {
        HavamaniaDialog(
            onDismissRequest = { showComingSoonDialog = false },
            title = "BİLGİ",
            text = comingSoonTitle,
            confirmText = "TAMAM",
            onConfirm = { showComingSoonDialog = false }
        )
    }
}

@Composable
private fun SettingsGroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
        color = HavamaniaTheme.colors.accent,
        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
    )
}

@Composable
internal fun WeatherCacheSettingsAction(state: WeatherCacheClearState, onClear: () -> Unit, onDismiss: () -> Unit) {
    SettingsClickRow(
        title = "Önbelleği Temizle",
        value = if (state == WeatherCacheClearState.CLEARING) "Temizleniyor…" else "İndirilen hava verilerini kaldırır",
        icon = Icons.Rounded.Cached,
        isVertical = true,
        enabled = state != WeatherCacheClearState.CLEARING,
        onClick = onClear
    )
    if (state == WeatherCacheClearState.SUCCESS || state == WeatherCacheClearState.ERROR) {
        val failed = state == WeatherCacheClearState.ERROR
        HavamaniaDialog(
            onDismissRequest = onDismiss,
            title = "Önbellek temizliği",
            text = if (failed) "Önbellek temizlenemedi. Lütfen tekrar deneyin." else "Hava durumu önbelleği temizlendi.",
            confirmText = if (failed) "Tekrar dene" else "Tamam",
            dismissText = if (failed) "Vazgeç" else null,
            onConfirm = if (failed) onClear else onDismiss
        )
    }
}

@Composable
internal fun SettingsIssueDialog(issue: SettingsIssue?, onDismiss: () -> Unit, onReload: () -> Unit) {
    if (issue == null) return
    val loading = issue == SettingsIssue.LOAD
    HavamaniaDialog(
        onDismissRequest = onDismiss,
        title = if (loading) "Ayarlar yüklenemedi" else "Ayar kaydedilemedi",
        text = if (loading) "Ayarlar okunamadı. Lütfen yeniden yükleyin." else "Değişiklik kaydedilemedi. Lütfen ayarı yeniden seçin.",
        confirmText = if (loading) "Yeniden yükle" else "Tamam",
        dismissText = if (loading) "Vazgeç" else null,
        onConfirm = if (loading) onReload else onDismiss
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = HavamaniaTheme.colors.surface.copy(alpha = if (HavamaniaTheme.colors.isDark) 0.5f else 0.8f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, HavamaniaTheme.colors.border.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsNavRow(title: String, subtitle: String?, icon: ImageVector, onClick: () -> Unit) {
    val themeColors = HavamaniaTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = themeColors.accent.copy(alpha = 0.1f),
            shape = CircleShape,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = themeColors.accent, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = themeColors.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = themeColors.textSecondary)
            }
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = themeColors.textMuted)
    }
}

@Composable
internal fun SettingsClickRow(
    title: String,
    value: String?,
    icon: ImageVector,
    contentColor: Color = HavamaniaTheme.colors.textPrimary,
    isVertical: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val themeColors = HavamaniaTheme.colors
    BoxWithConstraints(Modifier.fillMaxWidth()) {
    val stackValue = isVertical || maxWidth < 360.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    Row(
        modifier = Modifier
            .fillMaxWidth().heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = themeColors.accent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))

        if (stackValue) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.sp
                    ),
                    color = contentColor,
                    softWrap = true
                )
                if (value != null) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                        color = themeColors.textSecondary,
                        softWrap = true
                    )
                }
            }
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = themeColors.accent
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = themeColors.textMuted,
            modifier = Modifier.size(16.dp)
        )
    }
    }
}

@Composable
private fun SettingsToggleRow(title: String, subtitle: String?, icon: ImageVector, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val themeColors = HavamaniaTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = themeColors.accent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = themeColors.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = themeColors.textSecondary)
            }
        }
        HavamaniaToggle(checked = checked, modifier = Modifier.semantics { contentDescription = title }, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun NotificationSettingsSection(enabled: Boolean, systemAllowed: Boolean,
    onToggle: (Boolean) -> Unit, onSystemSettings: () -> Unit) {
    Column {
        SettingsToggleRow("Bildirimler", if (enabled) "Hava ve seyahat uyarıları" else "Hava ve seyahat uyarıları kapalı",
            Icons.Rounded.Notifications, enabled, onToggle)
        if (enabled) {
            if (!systemAllowed) Text(
                "Android bildirim izni kapalı. Bildirim alabilmek için sistem ayarlarından izin verin.",
                style = MaterialTheme.typography.bodySmall,
                color = HavamaniaTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            TextButton(onClick = onSystemSettings,
                modifier = Modifier.padding(horizontal = 8.dp).heightIn(min = 48.dp)) {
                Text("Android ayarlarını aç", color = HavamaniaTheme.colors.accent)
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    Divider(modifier = Modifier.padding(horizontal = 16.dp), color = HavamaniaTheme.colors.divider.copy(alpha = 0.05f))
}

@Composable
internal fun PremiumSettingsCard(isPremium: Boolean, onClick: () -> Unit) {
    val themeColors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles

    Surface(
        onClick = onClick,
        color = if (isPremium) themeColors.success.copy(alpha = 0.1f) else themeColors.accent.copy(alpha = 0.1f),
        shape = RoundedCornerShape(themeStyles.radiusMedium),
        border = BorderStroke(1.dp, if (isPremium) themeColors.success.copy(alpha = 0.3f) else themeColors.accent.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(if (isPremium) themeColors.success.copy(alpha = 0.2f) else themeColors.accent.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPremium) Icons.Rounded.VerifiedUser else Icons.Rounded.AutoAwesome,
                    null,
                    tint = if (isPremium) themeColors.success else themeColors.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isPremium) "Havamania Premium Üyesi" else "Havamania Premium",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Black),
                    color = themeColors.textPrimary
                )
                Text(
                    if (isPremium) "Tüm özellikler açık." else "Çok yakında hizmetinizde.",
                    style = MaterialTheme.typography.bodySmall,
                    color = themeColors.textSecondary
                )
            }
            if (!isPremium) {
                Icon(Icons.Rounded.ChevronRight, null, tint = themeColors.accent)
            }
        }
    }
}

@Composable
fun ThemeSelectionDialog(currentTheme: AppTheme, onThemeSelected: (AppTheme) -> Unit, onDismiss: () -> Unit) {
    val themeColors = HavamaniaTheme.colors
    HavamaniaDialog(
        onDismissRequest = onDismiss,
        title = "Görünüm seç",
        text = "",
        confirmText = "Kapat",
        onConfirm = onDismiss,
        scrollableContent = true,
        content = {
            Column {
                AppTheme.entries.forEach { theme ->
                    Row(
                        modifier = Modifier.fillMaxWidth().selectable(selected = theme == currentTheme,
                            role = androidx.compose.ui.semantics.Role.RadioButton,
                            onClick = { onThemeSelected(theme) }).heightIn(min = 48.dp).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = theme == currentTheme, onClick = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(theme.title, color = themeColors.textPrimary, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    )
}

@Composable
fun LanguageSelectionDialog(currentLanguage: String, onLanguageSelected: (String) -> Unit, onDismiss: () -> Unit) {
    val themeColors = HavamaniaTheme.colors
    HavamaniaDialog(
        onDismissRequest = onDismiss,
        title = "Uygulama dili",
        text = "Uygulama şu anda Türkçe olarak kullanılabilir.",
        confirmText = "Kapat",
        onConfirm = onDismiss,
        scrollableContent = true,
        content = {
            Column {
                listOf("TR" to "Türkçe", "EN" to "English").forEach { (code, name) ->
                    val enabled = AppLanguageSupport.isSupported(code)
                    val selected = enabled && code == AppLanguageSupport.resolve(currentLanguage)
                    Row(
                        modifier = Modifier.fillMaxWidth().selectable(
                            selected = selected, enabled = enabled,
                            role = androidx.compose.ui.semantics.Role.RadioButton,
                            onClick = { if (enabled) onLanguageSelected(code) }
                        ).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected, enabled = enabled, onClick = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, color = if (enabled) themeColors.textPrimary else themeColors.textSecondary)
                            if (!enabled) Text("Henüz kullanılamıyor", style = MaterialTheme.typography.bodySmall,
                                color = themeColors.textSecondary)
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun ToneSelectionDialog(currentTone: AssistantTone, onToneSelected: (AssistantTone) -> Unit, onDismiss: () -> Unit) {
    val themeColors = HavamaniaTheme.colors
    HavamaniaDialog(
        onDismissRequest = onDismiss,
        title = "Asistan üslubu",
        text = "",
        confirmText = "Kapat",
        onConfirm = onDismiss,
        scrollableContent = true,
        content = {
            Column {
                AssistantTone.entries.forEach { tone ->
                    Row(
                        modifier = Modifier.fillMaxWidth().selectable(selected = tone == currentTone,
                            role = androidx.compose.ui.semantics.Role.RadioButton,
                            onClick = { onToneSelected(tone) }).heightIn(min = 48.dp).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = tone == currentTone, onClick = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tone.title, fontWeight = FontWeight.Bold, color = themeColors.textPrimary)
                            Text(tone.description, style = MaterialTheme.typography.bodySmall, color = themeColors.textSecondary)
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun AccountDeleteDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit, busy: Boolean = false, error: String? = null) {
    var password by remember { mutableStateOf("") }
    var confirmText by remember { mutableStateOf("") }
    val themeColors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles

    HavamaniaDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = "Hesabımı Sil",
        text = "Hesabınız, verileriniz ve analizleriniz kalıcı olarak silinecektir. Devam etmek için şifrenizi girin ve 'SİL' yazın.",
        confirmText = "HESABI SİL",
        dismissText = "Vazgeç",
        dismissEnabled = !busy,
        confirmColor = themeColors.error,
        confirmEnabled = !busy && confirmText == "SİL" && password.isNotBlank(),
        onConfirm = { onConfirm(password) },
        scrollableContent = true,
        content = {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Şifre") },
                    modifier = Modifier.fillMaxWidth().testTag("account-delete-password"),
                    enabled = !busy,
                    singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    shape = RoundedCornerShape(themeStyles.radiusSmall)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmText,
                    onValueChange = { confirmText = it },
                    label = { Text("Onaylamak için 'SİL' yazın") },
                    modifier = Modifier.fillMaxWidth().testTag("account-delete-confirmation"),
                    enabled = !busy,
                    singleLine = true,
                    shape = RoundedCornerShape(themeStyles.radiusSmall),
                    placeholder = { Text("SİL") }
                )
            }
        }
    )
}


@Composable
internal fun WindUnitSelectionDialog(current: WindSpeedUnit, onSelect: (WindSpeedUnit) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Rüzgâr birimi") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                WindSpeedUnit.entries.forEach { unit ->
                    Row(Modifier.fillMaxWidth().selectable(selected = unit == current,
                        role = androidx.compose.ui.semantics.Role.RadioButton,
                        onClick = { onSelect(unit); onDismiss() }).padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = unit == current, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text("${unit.title} (${unit.symbol})")
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } })
}
