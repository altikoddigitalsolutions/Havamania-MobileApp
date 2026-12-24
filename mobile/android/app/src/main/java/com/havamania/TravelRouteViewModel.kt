package com.havamania

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.job
import kotlinx.coroutines.Job
import java.time.Instant

class TravelRouteViewModel @JvmOverloads constructor(application: Application,
    private val tripSource: ((String, String) -> Flow<TravelPlan?>)? = null,
    private val auth: com.google.firebase.auth.FirebaseAuth = com.google.firebase.auth.FirebaseAuth.getInstance(),
    private val deviceOrigin: (suspend () -> GeoPoint?)? = null,
    private val routeProvider: RouteProvider = OsrmRouteProvider(),
    private val analysisServices: RouteAnalysisServices = DefaultRouteAnalysisServices(application)
) : AndroidViewModel(application) {
    private val database = WeatherDatabase.getDatabase(application)
    private val dao = database.weatherDao()
    private val locationTracker: LocationTracker = DefaultLocationTracker(
        com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(application),
        application
    )

    private val _trip = MutableStateFlow<TravelPlan?>(null)
    val trip: StateFlow<TravelPlan?> = _trip.asStateFlow()

    private val _routeState = MutableStateFlow<RouteResult?>(null)
    val routeState: StateFlow<RouteResult?> = _routeState.asStateFlow()

    private val _waypoints = MutableStateFlow<List<RouteWaypoint>>(emptyList())
    val waypoints: StateFlow<List<RouteWaypoint>> = _waypoints.asStateFlow()

    private val _startWeather = MutableStateFlow<WaypointWeather?>(null)
    val startWeather: StateFlow<WaypointWeather?> = _startWeather.asStateFlow()

    private val _endWeather = MutableStateFlow<WaypointWeather?>(null)
    val endWeather: StateFlow<WaypointWeather?> = _endWeather.asStateFlow()

    private val analysis = RouteAnalysisRun()
    val isAnalyzing = analysis.running

    private val _isAnalyzed = MutableStateFlow(false)
    val isAnalyzed: StateFlow<Boolean> = _isAnalyzed.asStateFlow()

    private val _hasIncompleteForecast = MutableStateFlow(false)
    val hasIncompleteForecast: StateFlow<Boolean> = _hasIncompleteForecast.asStateFlow()

    private val _analysisError = MutableStateFlow<String?>(null)
    val analysisError: StateFlow<String?> = _analysisError.asStateFlow()

    private val _inputIssue = MutableStateFlow(false)
    internal val inputIssue = _inputIssue.asStateFlow()

    private val _tripMissing = MutableStateFlow(false)
    internal val tripMissing = _tripMissing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _departureMillis = MutableStateFlow<Long?>(null)
    val departureMillis: StateFlow<Long?> = _departureMillis.asStateFlow()

    private val _departureState = MutableStateFlow(RouteDepartureUiState())
    internal val departureState = _departureState.asStateFlow()

    private val calculationGate = RouteCalculationGate()
    private var tripJob: kotlinx.coroutines.Job? = null
    private var routeJob: kotlinx.coroutines.Job? = null
    private fun currentOwner(): String = auth.currentUser?.uid ?: "legacy"
    private var observedOwner = currentOwner()
    private val authListener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { refreshOwner() }

    init { auth.addAuthStateListener(authListener) }

    private fun refreshOwner() {
        val next = currentOwner()
        if (next == observedOwner) return
        observedOwner = next
        tripJob?.cancel()
        tripJob = null
        calculationGate.reset()
        resetRoute()
        _trip.value = null
        _tripMissing.value = true
        _errorMessage.value = "Hesabın değişti. Seyahati listenden yeniden aç."
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        analysis.cancel()
        tripJob?.cancel()
        routeJob?.cancel()
    }

    fun loadTrip(tripId: String?) {
        refreshOwner()
        _tripMissing.value = false
        tripJob?.cancel()
        calculationGate.reset()
        resetRoute()
        _trip.value = null
        _departureMillis.value = null

        if (tripId == null || !validTripId(tripId)) {
            _tripMissing.value = true
            _errorMessage.value = "Seyahat bulunamadı."
            return
        }

        val uid = currentOwner()
        tripJob = viewModelScope.launch {
            if (BuildConfig.DEBUG) {
                Log.d("RouteVM", "Observing trip: $tripId")
            }
            try {
                val source = tripSource?.invoke(tripId, uid)
                    ?: dao.getTravelPlanByIdFlow(tripId, uid).map { it?.toDomain() }
                source.collect { received ->
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    if (currentOwner() != uid) return@collect
                    val plan = received?.takeIf { it.userId == uid && it.id == tripId }
                    if (plan != null) {
                        _tripMissing.value = false
                        _trip.value = plan
                        if (calculationGate.shouldRecalculate(plan)) calculateRoute(plan)
                    } else {
                        calculationGate.reset()
                        resetRoute()
                        _trip.value = null
                        _tripMissing.value = true
                        _errorMessage.value = "Seyahat bulunamadı."
                    }
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                if (currentOwner() != uid) return@launch
                calculationGate.reset()
                resetRoute()
                _trip.value = null
                _tripMissing.value = false
                _errorMessage.value = "Seyahat cihazdan yüklenemedi. Tekrar deneyebilirsin."
                if (BuildConfig.DEBUG) Log.e("RouteVM", "Local trip observation failed", error)
            }
        }
    }

    private fun resetRoute() {
        _inputIssue.value = false
        analysis.cancel()
        routeJob?.cancel()
        routeJob = null
        _routeState.value = null
        _waypoints.value = emptyList()
        _startWeather.value = null
        _endWeather.value = null
        _isAnalyzed.value = false
        _hasIncompleteForecast.value = false
        _analysisError.value = null
        _errorMessage.value = null
        _departureMillis.value = null
        _departureState.value = RouteDepartureUiState()
    }

    private fun calculateRoute(plan: TravelPlan) {
        if (BuildConfig.DEBUG) {
            Log.d("RouteVM", "Calculating route.")
        }
        resetRoute()
        if (plan.departureDateTime != null) _departureState.value = RouteDepartureUiState(loading = true)
        routeJob = viewModelScope.launch {
            tripLocationError(plan)?.let { message ->
                _inputIssue.value = true
                _errorMessage.value = message
                _routeState.value = RouteResult.Error(message)
                _departureState.value = RouteDepartureUiState()
                return@launch
            }
            var origin = plan.originPoint?.let { GeoPoint(it.first, it.second) }

            if (origin == null) {
                try {
                    origin = if (deviceOrigin != null) deviceOrigin.invoke() else resolveDeviceRouteOrigin(locationTracker)
                    coroutineContext.ensureActive()
                    if (origin == null) {
                        _errorMessage.value = "Rotayı oluşturmak için başlangıç konumuna ihtiyacımız var. Lütfen cihaz konumunu açın veya bir kalkış yeri seçin."
                        _routeState.value = RouteResult.Error("Konum alınamadı")
                        _departureState.value = RouteDepartureUiState()
                        return@launch
                    }
                } catch (e: SecurityException) {
                    coroutineContext.ensureActive()
                    _errorMessage.value = "Konum izni verilmedi. Rotayı görmek için izin vermelisin."
                    _routeState.value = RouteResult.Error("İzin hatası")
                    _departureState.value = RouteDepartureUiState()
                    return@launch
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    coroutineContext.ensureActive()
                    _errorMessage.value = "Konum hizmetine ulaşılamıyor."
                    _routeState.value = RouteResult.Error("GPS hatası")
                    _departureState.value = RouteDepartureUiState()
                    return@launch
                }
            }

            val dest = GeoPoint(plan.latitude, plan.longitude)
            coroutineContext.ensureActive()
            val result = try {
                routeProvider.getRoute(origin, dest)
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                coroutineContext.ensureActive()
                RouteResult.Error("Güzergâh alınamadı. Lütfen tekrar deneyin.", error)
            }
            coroutineContext.ensureActive()
            _routeState.value = result
            if (result !is RouteResult.Success) _departureState.value = RouteDepartureUiState()

            if (result is RouteResult.Success) {
                val sampled = RouteSampler.sample(result.route)
                _waypoints.value = sampled
                if (plan.departureDateTime != null) {
                    _departureState.value = RouteDepartureUiState(loading = true)
                    try {
                        val state = kotlinx.coroutines.withTimeout(10_000) {
                            resolveRouteScreenClock(plan, origin, Instant.now()) { lat, lon ->
                                analysisServices.timezone(GeoPoint(lat, lon))
                            }
                        }
                        coroutineContext.ensureActive()
                        _departureState.value = state
                        _departureMillis.value = state.clock?.departure?.toEpochMilli()
                    } catch (error: Exception) {
                        coroutineContext.ensureActive()
                        if (error is kotlinx.coroutines.CancellationException && error !is kotlinx.coroutines.TimeoutCancellationException) throw error
                        _departureState.value = RouteDepartureUiState(error = "Çıkış konumunun saat dilimi alınamadı. Tekrar deneyin.")
                    }
                }
            }
        }
    }

    suspend fun analyzeWeather(): Unit = coroutineScope {
        if (isAnalyzing.value) return@coroutineScope
        val analysisRouteJob = routeJob ?: return@coroutineScope
        val plan = _trip.value ?: return@coroutineScope
        if (plan.userId != currentOwner()) return@coroutineScope
        val routeResult = _routeState.value as? RouteResult.Success ?: return@coroutineScope
        val depMillis = _departureMillis.value ?: return@coroutineScope

        if (!routeClockEligible(plan, _departureState.value.clock, Instant.now())) {
            _analysisError.value = "Bu seyahatin güzergâh hava analizi henüz kullanılamıyor. Kalkış tarihini ve saatini kontrol edin."
            return@coroutineScope
        }

        _analysisError.value = null
        val currentAnalysis = coroutineContext.job
        analysis.start(currentAnalysis)
        try {
            val forecastPoints = routeResult.route.forecastWaypoints(depMillis)
            val denseWithEtas = forecastPoints.drop(1).dropLast(1)
            val weatherResults = analysisServices.weatherAtBatch(
                forecastPoints.map { it.location },
                forecastPoints.map { it.etaEpochMillis }
            )
            coroutineContext.ensureActive()
            if (routeJob !== analysisRouteJob || plan.userId != currentOwner()) return@coroutineScope
            if (weatherResults.size != forecastPoints.size || weatherResults.all { it == null }) {
                _analysisError.value = "Güzergâh için hava tahmini alınamadı. Daha sonra tekrar deneyin."
                return@coroutineScope
            }

            val middleWeather = weatherResults.drop(1).dropLast(1)
            val denseWithWeather = denseWithEtas.mapIndexed { idx, wp ->
                wp.copy(weather = middleWeather.getOrNull(idx))
            }

            // Keep location and ETA together with the weather that was actually sampled.
            val normalWithWeather = RouteSampler.sample(routeResult.route).mapNotNull { point ->
                denseWithWeather.minByOrNull {
                    kotlin.math.abs(it.cumulativeDistanceMeters - point.cumulativeDistanceMeters)
                }
            }.distinctBy { it.cumulativeDistanceMeters }
            val limitedWaypoints = RouteWaypointSelector.select(normalWithWeather, denseWithWeather)

            // Weather is useful before optional place names are resolved.
            coroutineContext.ensureActive()
            if (routeJob !== analysisRouteJob || plan.userId != currentOwner()) return@coroutineScope
            _startWeather.value = weatherResults.first()
            _endWeather.value = weatherResults.last()
            _waypoints.value = limitedWaypoints
            _hasIncompleteForecast.value = weatherResults.any { it == null || it.hasIncompleteData }
            _isAnalyzed.value = true

            val geocodedWaypoints = resolveRoutePlaceNames(limitedWaypoints, analysisServices::placeName)
            coroutineContext.ensureActive()
            if (routeJob !== analysisRouteJob || plan.userId != currentOwner()) return@coroutineScope
            _waypoints.value = geocodedWaypoints
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
if (BuildConfig.DEBUG) {
                Log.e("RouteVM", "Analysis failed", e)
}
            if (routeJob === analysisRouteJob) {
                _analysisError.value = "Hava durumu analizi başarısız oldu."
            }
        } finally {
            analysis.finish(currentAnalysis)
        }
    }
}

internal suspend fun resolveDeviceRouteOrigin(tracker: LocationTracker): GeoPoint? =
    tracker.getCurrentLocation()?.let { GeoPoint(it.latitude, it.longitude) }

internal class RouteAnalysisRun {
    private var job: Job? = null
    private val _running = MutableStateFlow(false)
    val running = _running.asStateFlow()

    fun start(current: Job) {
        job = current
        _running.value = true
    }

    fun cancel() {
        val previous = job
        job = null
        _running.value = false
        previous?.cancel()
    }

    fun finish(current: Job) {
        if (job !== current) return
        job = null
        _running.value = false
    }
}
