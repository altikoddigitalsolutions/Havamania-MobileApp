package com.havamania

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.havamania.ui.theme.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiHistoryDetailScreen(
    itemId: String,
    onBack: () -> Unit,
    viewModel: AiHistoryViewModel = viewModel()
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    val owner by viewModel.detailOwner.collectAsStateWithLifecycle()
    LaunchedEffect(itemId, owner) { viewModel.loadDetail(itemId) }

    HavamaniaScreen(
        topBar = {
            HavamaniaTopBar(
                title = "Sohbet detayı",
                onBack = onBack
            )
        }
    ) { padding ->
        AiHistoryDetailBody(state, owner, itemId, { viewModel.loadDetail(itemId) }, Modifier.padding(padding)) { item, modifier ->
            AiHistoryDetailPhotoContent(item, owner, modifier) { viewModel.ensureDetailAvailable(owner, itemId) }
        }
    }
}

@Composable
internal fun AiHistoryDetailBody(state: AiHistoryDetailState, owner: String, itemId: String,
    onRetry: () -> Unit, modifier: Modifier = Modifier,
    photoContent: @Composable (AiHistoryEntity, Modifier) -> Unit) {
    val themeColors = HavamaniaTheme.colors
    val item = (state as? AiHistoryDetailState.Ready)?.item
        ?.takeIf { it.userId == owner && it.id == itemId }
    if (item != null) photoContent(item, modifier)
    else Column(modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        when (state) {
            AiHistoryDetailState.Loading, is AiHistoryDetailState.Ready -> {
                CircularProgressIndicator()
                Text("Kayıt yükleniyor", color = themeColors.textPrimary)
            }
            AiHistoryDetailState.Failed -> {
                Text("Kayıt yüklenemedi. Bağlantını kontrol edip tekrar deneyebilirsin.", color = themeColors.textPrimary)
                TextButton(onClick = onRetry) { Text("Tekrar dene") }
            }
            AiHistoryDetailState.Missing -> Text("Kayıt bulunamadı", color = themeColors.textPrimary)
        }
    }
}

@Composable
internal fun AiHistoryDetailMessages(item: AiHistoryEntity, modifier: Modifier = Modifier, photoAccess: AssistantPhotoAccess? = null) {
    val themeColors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles
    val dateFormat = remember { SimpleDateFormat("d MMMM yyyy, HH:mm", Locale.forLanguageTag("tr")) }
    val dateStr = remember(item.timestamp) { dateFormat.format(Date(item.timestamp)) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(themeStyles.pagePadding),
        verticalArrangement = Arrangement.spacedBy(themeStyles.spacingMD)
    ) {
        item {
            Column {
                Text(
                    text = dateStr,
                    style = HavamaniaTheme.typography.label.copy(fontWeight = FontWeight.Bold),
                    color = themeColors.accent
                )
                Spacer(modifier = Modifier.height(themeStyles.spacingSM))
                Text(
                    text = item.title,
                    style = HavamaniaTheme.typography.screenTitle.copy(fontWeight = FontWeight.Black),
                    color = themeColors.textPrimary
                )
                if (item.cityName != null) {
                    Text(
                        text = item.cityName,
                        style = HavamaniaTheme.typography.cardTitle,
                        color = themeColors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.height(themeStyles.spacingMD))
            }
        }
        items(item.messages) { msg ->
            ChatBubble(message = msg, c = themeColors, onRetry = null, onActionClick = null, photoAccess = photoAccess)
        }
    }
}

/** Read-only photo access for saved history; never sends a model request or modifies the record. */
@Composable
internal fun AiHistoryDetailPhotoContent(item: AiHistoryEntity, owner: String, modifier: Modifier,
    services: AssistantHistoryPhotoServices? = null,
    ensureVisible: suspend () -> Unit) {
    key(owner, item.id) {
        val scope = rememberCoroutineScope()
        val repository = remember { AiAssistantRepository() }
        val consent = remember(services) { AssistantConsentController(scope,
            services?.currentOwner ?: { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "legacy" },
            services?.consentGateway ?: defaultAssistantConsentGateway()) }
        val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
        LaunchedEffect(consent, owner) {
            assistantPhotoPrivacyChanges(context, owner).collect { consent.onPhotoPrivacy(owner, it) }
        }
        AssistantConsentForegroundCheck(consent)
        val consentState by consent.state.collectAsStateWithLifecycle()
        var generation by remember { mutableIntStateOf(0) }
        var blocked by remember { mutableStateOf(false) }
        var retry by remember { mutableIntStateOf(0) }
        var recovery by remember { mutableStateOf(HistoryPhotoRecovery.IDLE) }
        var recovered by remember(item.messages) { mutableStateOf(item.messages) }
        val unavailable = remember { mutableSetOf<String>() }
        DisposableEffect(consent) { onDispose { consent.reset() } }
        fun revoke() { blocked = true; generation++; consent.revoke() }
        AssistantConsentDialog(consentState, consent::save, ::revoke,
            { if (consentState.retry == ConsentRetry.REVOKE || consentState.withdrawalPending) revoke() else consent.retry() },
            consent::dismiss)
        LaunchedEffect(consentState.allowed, consentState.visible, consentState.document?.accepted) {
            if (!blocked && consentState.document?.accepted == false) {
                blocked = true; generation++
            } else if (blocked && consentState.allowed && !consentState.visible) {
                blocked = false; retry++
            }
        }
        LaunchedEffect(item.messages, retry, blocked) {
            if (blocked || item.messages.none { it.isUser && it.photoCount > 0 && it.attachmentIds.isEmpty() }) return@LaunchedEffect
            recovery = HistoryPhotoRecovery.LOADING
            try {
                ensureVisible()
                val photos = services?.list?.invoke(item.id, owner) ?: repository.listHistoryPhotos(item.id, owner)
                ensureVisible()
                recovered = recoverHistoryPhotoIds(item.messages, photos)
                recovery = HistoryPhotoRecovery.DONE
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (error: Exception) {
                recovery = if (error is AssistantPhotoReadFailure && error.problem == PhotoReadProblem.NOT_FOUND)
                    HistoryPhotoRecovery.UNAVAILABLE else HistoryPhotoRecovery.FAILED
            }
        }
        val photoAccess = AssistantPhotoAccess("$owner:${item.id}:$generation", read = { id, variant ->
            if (blocked || owner == "legacy" || item.userId != owner)
                throw AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "Fotoğrafı açmak için asistan izinlerini kontrol et.")
            if (id in unavailable) throw AssistantPhotoReadFailure(PhotoReadProblem.NOT_FOUND, "Fotoğraf artık kullanılamıyor.")
            val startGeneration = generation
            try {
                ensureVisible()
                val bytes = services?.read?.invoke(id, variant, owner) ?: repository.readHistoryPhoto(id, variant, owner)
                ensureVisible()
                if (startGeneration != generation || blocked) throw kotlinx.coroutines.CancellationException("Photo access changed")
                bytes
            } catch (error: AssistantPhotoReadFailure) {
                if (error.problem == PhotoReadProblem.NOT_FOUND) unavailable.add(id)
                throw error
            }
        }, recovery = recovery, recover = { retry++ }, openPermissions = { consent.open() }, owner = owner, locallyBlocked = blocked)
        AiHistoryDetailMessages(item.copy(messages = recovered), modifier, photoAccess)
    }
}

/** Internal boundary used to exercise the complete history/consent UI without live mutations. */
internal data class AssistantHistoryPhotoServices(
    val currentOwner: () -> String,
    val consentGateway: AssistantConsentGateway,
    val read: suspend (String, String, String) -> ByteArray,
    val list: suspend (String, String) -> List<AssistantHistoryPhoto>
)
