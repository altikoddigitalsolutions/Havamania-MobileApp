package com.havamania

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.havamania.ui.theme.*
import java.time.LocalDate
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

enum class TravelFilter { UPCOMING, PAST, ARCHIVED }

@Composable
internal fun travelGuideBackAction(guideOpen: Boolean, closeGuide: () -> Unit, navigateBack: () -> Unit): () -> Unit {
    BackHandler(enabled = guideOpen, onBack = closeGuide)
    return if (guideOpen) closeGuide else navigateBack
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelPlannerScreen(
    viewModel: TravelViewModel = viewModel(),
    initialCity: String? = null,
    initialTripType: String? = null,
    initialStartDate: String? = null,
    focusId: String? = null,
    highlight: String? = null,
    onViewRoute: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val themeColors = HavamaniaTheme.colors
    val themeStyles = HavamaniaTheme.styles
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val uploadRetrying by viewModel.uploadRetrying.collectAsStateWithLifecycle()
    val deletionRetrying by viewModel.deletionRetrying.collectAsStateWithLifecycle()
    val uploadSyncError by viewModel.uploadSyncError.collectAsStateWithLifecycle()
    val deletionSyncError by viewModel.deletionSyncError.collectAsStateWithLifecycle()
    val retrying = uploadRetrying || deletionRetrying
    val pendingDeletions by viewModel.pendingDeletions.collectAsStateWithLifecycle()
    val pendingUploads by viewModel.pendingUploads.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val loadError by viewModel.loadError.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    val session by viewModel.sessionVersion.collectAsStateWithLifecycle()
    val editorUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "legacy"
    var editor by rememberTravelEditor(editorUid)
    var timeEditId by rememberSaveable(editorUid) { mutableStateOf<String?>(null) }
    var previousSession by remember { mutableStateOf(session) }
    LaunchedEffect(session, editorUid) {
        if (previousSession != 0L && previousSession != session) editor = TravelEditorContext(editorUid)
        previousSession = session
    }

    val responsive = LocalResponsiveValues.current
    val windowSize = LocalWindowSize.current
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    val today by viewModel.today.collectAsStateWithLifecycle()

    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            calendarDateChanges().collect { viewModel.refreshToday() }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.loadPlans()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // UI Events (Snackbar)
    LaunchedEffect(viewModel, snackbarHostState) {
        collectSessionMessages(viewModel.sessionVersion, viewModel.uiEvent) { event ->
            if (event.startsWith("DUPLICATE_TRIP|") || event.startsWith("PAST_TRIP_ERROR|")) {
                snackbarHostState.showSnackbar(event.substringAfter("|"))
            } else {
                snackbarHostState.showSnackbar(event)
            }
        }
    }

    var planForSummary by remember { mutableStateOf<TravelPlan?>(null) }
    var deleteConfirmPlan by remember { mutableStateOf<TravelPlan?>(null) }
    val showMigrationDialog = remember { mutableStateOf(false) }

    val context = LocalContext.current
    val auth = remember { com.google.firebase.auth.FirebaseAuth.getInstance() }
    val currentUid = auth.currentUser?.uid ?: "legacy"

    val migrationChoiceMade by remember { ThemeManager.getMigrationChoiceMade(context, currentUid) }.collectAsState(initial = true)

    LaunchedEffect(currentUid, plans) {
        if (currentUid != "legacy" && !migrationChoiceMade) {
            val legacyPlans = WeatherDatabase.getDatabase(context).weatherDao().getAllTravelPlans("legacy")
            if (legacyPlans.isNotEmpty()) {
                showMigrationDialog.value = true
            }
        }
    }

    var plannerState by rememberTravelPlannerState(editorUid, session, today)
    val selectedDate = LocalDate.parse(plannerState.date)
    val selectedFilter = plannerState.filter

    LaunchedEffect(initialCity, initialTripType, initialStartDate) {
        if (initialCity != null && !editor.initialHandled) {
            val start = suggestedTravelDate(initialStartDate, today)
            if (start == null) {
                editor = editor.copy(initialHandled = true)
                snackbarHostState.showSnackbar(INVALID_SUGGESTED_TRAVEL_DATE)
                return@LaunchedEffect
            }

            plannerState = plannerState.copy(date = start.toString())

            val type = try {
                if (initialTripType != null) TripType.valueOf(initialTripType) else TripType.VACATION
            } catch(e: Exception) { TripType.VACATION }

            editor = editor.copy(open = true, initialHandled = true,
                prefillCity = initialCity, prefillType = type.name, prefillDate = start.toString(),
                prefillId = java.util.UUID.randomUUID().toString())
        }
    }

    val focusHandled = focusId != null && plannerState.handledFocusId == focusId
    LaunchedEffect(focusId, plans, focusHandled) {
        if (!focusHandled && focusId != null && plans.isNotEmpty()) {
            val targetTrip = plans.find { it.id == focusId }
            if (targetTrip != null) {
                plannerState = plannerState.copy(handledFocusId = focusId, date = targetTrip.startDate.toString())
                val status = TravelStatusResolver.getStatus(targetTrip.startDate, targetTrip.endDate, today)
                plannerState = plannerState.copy(filter = if (targetTrip.isArchived) TravelFilter.ARCHIVED
                                 else if (status == TravelStatus.PAST) TravelFilter.PAST
                                 else TravelFilter.UPCOMING)
            }
        }
    }

    val upcomingPlans = remember(plans, today) {
        plans.filter { !it.isArchived && TravelStatusResolver.getStatus(it.startDate, it.endDate, today) == TravelStatus.UPCOMING }
            .sortedBy { it.startDate }
    }
    val ongoingPlans = remember(plans, today) {
        plans.filter { !it.isArchived && TravelStatusResolver.getStatus(it.startDate, it.endDate, today) == TravelStatus.ONGOING }
            .sortedBy { it.startDate }
    }
    val pastPlans = remember(plans, today) {
        plans.filter { !it.isArchived && TravelStatusResolver.getStatus(it.startDate, it.endDate, today) == TravelStatus.PAST }
            .sortedByDescending { it.startDate }
    }
    val archivedPlans = remember(plans) {
        plans.filter { it.isArchived }
            .sortedByDescending { it.updatedAt }
    }

    val tripDates = remember(plans) {
        plans.filter { !it.isArchived }.flatMap { plan ->
            val dates = mutableListOf<LocalDate>()
            var curr = plan.startDate
            while (!curr.isAfter(plan.endDate)) {
                dates.add(curr)
                curr = curr.plusDays(1)
            }
            dates
        }.toSet()
    }

    val filteredPlans = remember(selectedFilter, upcomingPlans, ongoingPlans, pastPlans, archivedPlans) {
        when (selectedFilter) {
            TravelFilter.UPCOMING -> (ongoingPlans + upcomingPlans).sortedBy { it.startDate }
            TravelFilter.PAST -> pastPlans
            TravelFilter.ARCHIVED -> archivedPlans
        }
    }

    val displayPlans = remember(plans, selectedDate, selectedFilter, pastPlans, ongoingPlans, upcomingPlans, archivedPlans) {
        if (selectedFilter == TravelFilter.UPCOMING) {
            // Include ALL non-archived plans that overlap with selectedDate
            plans.filter {
                !it.isArchived &&
                !it.startDate.isAfter(selectedDate) &&
                !it.endDate.isBefore(selectedDate)
            }.sortedBy { it.startDate }
        } else {
            when (selectedFilter) {
                TravelFilter.PAST -> pastPlans
                TravelFilter.ARCHIVED -> archivedPlans
                else -> emptyList()
            }
        }
    }

    val nextTrip = remember(upcomingPlans, ongoingPlans) {
        if (ongoingPlans.isNotEmpty()) ongoingPlans.first()
        else upcomingPlans.firstOrNull()
    }

    var guideSelection by rememberTravelGuideSelection(editorUid, session)
    val expandedGuideId = guideSelection.visibleId(displayPlans.map { it.id },
        autoOpen = selectedFilter == TravelFilter.UPCOMING)
    val expandedGuidePlan = displayPlans.firstOrNull { it.id == expandedGuideId }
    val closeGuide: () -> Unit = {
        expandedGuideId?.let { guideSelection = guideSelection.close(it) }
    }
    val toggleGuide: (TravelPlan) -> Unit = { plan ->
        guideSelection = if (expandedGuideId == plan.id) guideSelection.close(plan.id)
            else guideSelection.open(plan.id)
    }
    val goBack = travelGuideBackAction(expandedGuidePlan != null, closeGuide, onBack)

    val filterChoices: @Composable () -> Unit = {
        TravelFilterChoices(selectedFilter, { plannerState = plannerState.copy(filter = it) },
            Modifier.padding(horizontal = responsive.pagePadding))
    }

    val tripListStatus: @Composable () -> Unit = {
        TripLoadStatusPanel(loadError, isLoading) { viewModel.loadPlans() }
        TripSyncStatusPanel(
            pendingUploads, pendingDeletions, retrying, isOnline,
            uploadSyncError, deletionSyncError,
            onRetry = {
                viewModel.retryPendingTripDeletions()
                viewModel.retryPendingTripUploads()
            }
        )
    }

    val travelPersonalization = key(editorUid) {
        val value by remember(context, editorUid) { ThemeManager.getPersonalizationSnapshot(context, editorUid) }
            .collectAsStateWithLifecycle(initialValue = PersonalizationProfile(uid = editorUid, personalizationEnabled = false))
        value
    }
    CompositionLocalProvider(LocalTravelPersonalization provides travelPersonalization) {
    HavamaniaScreen(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HavamaniaTopBar(
                title = "Seyahat Planlayıcı",
                onBack = goBack,
                actions = {
                    IconButton(
                        onClick = { editor = editor.create() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(themeColors.accent.copy(alpha = 0.1f))
                    ) {
                        Icon(Icons.Rounded.Add, "Seyahat ekle", tint = themeColors.accent)
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = 80.dp)
                    .then(
                        if (windowSize.isTablet || windowSize.isLargeTablet)
                            Modifier.widthIn(max = responsive.maxContentWidth)
                        else Modifier.fillMaxWidth()
                    )
            ) {
                if (windowSize.isTablet || windowSize.isLargeTablet) {
                    // Tablet layout: Two columns for summary/calendar and trip list, with full-width rich guide below when expanded
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                if (BuildConfig.DEBUG) {
                                    android.util.Log.d("HAVAMANIA_TABLET_LAYOUT_DEBUG", "TABLET_ROOT_HEIGHT_DP=${coords.size.height / 3}")
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    if (BuildConfig.DEBUG) {
                                        android.util.Log.d("HAVAMANIA_TABLET_LAYOUT_DEBUG", "TOP_ROW_HEIGHT_DP=${coords.size.height / 3}")
                                    }
                                },
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .onGloballyPositioned { coords ->
                                        if (BuildConfig.DEBUG) {
                                            android.util.Log.d("HAVAMANIA_TABLET_LAYOUT_DEBUG", "LEFT_COLUMN_HEIGHT_DP=${coords.size.height / 3}")
                                        }
                                    }
                            ) {
                                TravelCalendarStripe(
                                    selectedDate = selectedDate,
                                    onDateSelect = { plannerState = plannerState.copy(date = it.toString()) },
                                    tripDates = tripDates,
                                    today = today
                                )
                                if (nextTrip != null) {
                                    Spacer(Modifier.height(themeStyles.spacingMD))
                                    NextTripHero(nextTrip, today, onViewRoute)
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .onGloballyPositioned { coords ->
                                        if (BuildConfig.DEBUG) {
                                            android.util.Log.d("HAVAMANIA_TABLET_LAYOUT_DEBUG", "RIGHT_COLUMN_HEIGHT_DP=${coords.size.height / 3}")
                                        }
                                    }
                            ) {
                                filterChoices()
                                Spacer(Modifier.height(themeStyles.spacingMD))
                                tripListStatus()
                                TripListSection(
                                    filter = selectedFilter,
                                    plans = displayPlans,
                                    isLoading = isLoading && plans.isEmpty(),
                                    onFilterChange = { plannerState = plannerState.copy(filter = it) },
                                    selectedDate = selectedDate,
                                    onAddClick = { editor = editor.create() },
                                    onDelete = { deleteConfirmPlan = it },
                                    onEdit = { editor = editor.edit(it.id) },
                                    onEditDepartureTime = { timeEditId = it.id },
                                    onArchive = { viewModel.archiveTrip(it) },
                                    onUnarchive = { viewModel.unarchiveTrip(it) },
                                    onShowDetail = { planForSummary = it },
                                    onReanalyze = { viewModel.analyzeTravelWeather(it) },
                                    onViewRoute = onViewRoute,
                                    isOnline = isOnline,
                                    focusId = focusId,
                                    highlight = highlight,
                                    today = today,
                                    onToggleGuide = toggleGuide,
                                    expandedGuideId = expandedGuideId
                                )
                            }
                        }

                        if (expandedGuidePlan != null) {
                            Spacer(Modifier.height(themeStyles.spacingMD))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = responsive.pagePadding)
                                    .onGloballyPositioned { coords ->
                                        if (BuildConfig.DEBUG) {
                                            android.util.Log.d("HAVAMANIA_TABLET_LAYOUT_DEBUG", "RICH_GUIDE_Y_DP=${coords.positionInParent().y / 3}")
                                        }
                                    }
                            ) {
                                RichTravelGuideView(plan = expandedGuidePlan, today = today)
                            }
                        }
                    }
                } else {
                    // Phone layout: Single column
                    if (selectedFilter == TravelFilter.UPCOMING) {
                        TravelCalendarStripe(
                            selectedDate = selectedDate,
                            onDateSelect = { plannerState = plannerState.copy(date = it.toString()) },
                            tripDates = tripDates,
                            today = today
                        )
                        if (nextTrip != null) {
                            Spacer(Modifier.height(themeStyles.spacingMD))
                            NextTripHero(nextTrip, today, onViewRoute)
                        }
                        Spacer(Modifier.height(themeStyles.spacingMD))
                    }

                    filterChoices()

                    Spacer(Modifier.height(themeStyles.spacingMD))

                    tripListStatus()
                    TripListSection(
                        filter = selectedFilter,
                        plans = displayPlans,
                        isLoading = isLoading && plans.isEmpty(),
                        onFilterChange = { plannerState = plannerState.copy(filter = it) },
                        selectedDate = selectedDate,
                        onAddClick = { editor = editor.create() },
                        onDelete = { deleteConfirmPlan = it },
                        onEdit = { editor = editor.edit(it.id) },
                        onEditDepartureTime = { timeEditId = it.id },
                        onArchive = { viewModel.archiveTrip(it) },
                        onUnarchive = { viewModel.unarchiveTrip(it) },
                        onShowDetail = { planForSummary = it },
                        onReanalyze = { viewModel.analyzeTravelWeather(it) },
                        onViewRoute = onViewRoute,
                        isOnline = isOnline,
                        focusId = focusId,
                        highlight = highlight,
                        today = today,
                        modifier = Modifier.fillMaxWidth(),
                        onToggleGuide = toggleGuide,
                        expandedGuideId = expandedGuideId
                    )
                }

                Spacer(Modifier.height(100.dp))
            }
        }
    }

    }

    plans.firstOrNull { it.id == timeEditId && it.userId == editorUid }?.let { plan ->
        TravelDepartureTimeEditor(plan, onDismiss = { timeEditId = null },
            onSave = { time, expected, date, result ->
                viewModel.updateDepartureTime(plan.id, expected, date, time, result)
            })
    }

    TravelEditorHost(
        context = editor, plans = plans, owner = editorUid, loading = isLoading,
        onRetry = { viewModel.loadPlans() }, onDismiss = { editor = editor.close() }
    ) { basePlan, requireSelection ->
        AddTravelPlanDialog(
            viewModel = viewModel,
            editPlan = basePlan,
            requireDestinationSelection = requireSelection,
            onDismiss = { editor = editor.close() },
            onSave = { plan ->
                val activeUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "legacy"
                if (editor.owner == activeUid) viewModel.savePlan(plan) { saved ->
                    plannerState = plannerState.copy(handledFocusId = focusId, date = saved.startDate.toString(),
                        filter = if (saved.isArchived) TravelFilter.ARCHIVED else TravelFilter.UPCOMING)
                    guideSelection = guideSelection.open(saved.id)
                }
                editor = editor.close()
            }
        )
    }

    if (planForSummary != null) {
        planForSummary?.let { plan ->
            PastTravelDetailDialog(
                plan = plan,
                onDismiss = { planForSummary = null },
                onSaveNote = { note, rating ->
                    viewModel.updateTripNoteAndRating(plan.id, note, rating)
                }
            )
        }
    }

    if (deleteConfirmPlan != null) {
        deleteConfirmPlan?.let { plan ->
            HavamaniaDialog(
                onDismissRequest = { deleteConfirmPlan = null },
                title = "Seyahati Sil?",
                text = "${plan.city} seyahati kalıcı olarak silinecektir.",
                confirmText = "Sil",
                confirmColor = themeColors.error,
                icon = Icons.Rounded.DeleteForever,
                onConfirm = {
                    viewModel.deletePlan(plan.id)
                    deleteConfirmPlan = null
                }
            )
        }
    }

    if (showMigrationDialog.value) {
        HavamaniaDialog(
            onDismissRequest = { showMigrationDialog.value = false; viewModel.declineMigration() },
            title = "Verileri Aktar?",
            text = "Bu cihazdaki eski seyahat ve tercih verilerini hesabına aktarmak ister misin?",
            confirmText = "Hesabı Aktar",
            dismissText = "Aktarma",
            icon = Icons.Rounded.CloudUpload,
            onConfirm = {
                viewModel.migrateLegacyDataToUser()
                showMigrationDialog.value = false
            }
        )
    }
}
