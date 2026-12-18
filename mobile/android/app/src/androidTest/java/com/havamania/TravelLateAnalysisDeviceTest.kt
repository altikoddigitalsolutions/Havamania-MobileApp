package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

/** Real ViewModel/Room race, isolated QA guest and controlled analysis; no network request. */
class TravelLateAnalysisDeviceTest {
    private fun lateAnalysis(outcome: String) = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        check(FirebaseAuth.getInstance().currentUser == null)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val database = Room.inMemoryDatabaseBuilder(app, WeatherDatabase::class.java).build()
        val store = ViewModelStore()
        val online = MutableStateFlow(false)
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        var modelJob: Job? = null
        val date = LocalDate.now().plusDays(3)
        val plan = TravelPlan(id = "late-analysis", city = "Ankara", startDate = date, endDate = date,
            departureTime = "09:00", userNote = "İlk not", aiSuggestion = "Mevcut rehber",
            weatherAnalysisStatus = TravelWeatherAnalysisStatus.WEATHER_READY_ANALYSIS_READY)
        try {
            database.weatherDao().saveLocalTrip(plan.toEntity())
            lateinit var model: TravelViewModel
            instrumentation.runOnMainSync {
                model = TravelViewModel(app, database, { emptyList() }, object : NetworkMonitor {
                    override val isOnline = online
                }, analysisRunner = { source ->
                    started.complete(Unit)
                    release.await()
                    try {
                        when (outcome) {
                            "failure" -> throw IllegalStateException("Controlled old analysis failure")
                            "ready" -> source.copy(weatherSummary = "Eski yanıt", analyses = listOf(TravelWeatherAnalysis(tripId = source.id)))
                            else -> source.copy(weatherAnalysisStatus = TravelWeatherAnalysisStatus.WAITING_FOR_WINDOW)
                        }
                    } finally { returned.complete(Unit) }
                })
                store.put("travel", model)
                modelJob = model.viewModelScope.coroutineContext[Job]
            }
            val source = withTimeout(10000) { model.plans.first { it.size == 1 }.single() }
            online.value = true
            withTimeout(10000) { model.isOnline.first { it } }
            instrumentation.runOnMainSync { model.analyzeTravelWeather(source) }
            withTimeout(10000) { started.await() }
            online.value = false
            withTimeout(10000) { model.isOnline.first { !it } }
            val changed = source.copy(departureTime = "18:30", userNote = "Yeni not", weatherSummary = "Yeni hava")
            database.weatherDao().saveLocalTrip(changed.toEntity())
            val current = withTimeout(10000) { model.plans.first { it.singleOrNull()?.departureTime == "18:30" }.single() }
            assertTrue(current.updatedAt > source.updatedAt)
            release.complete(Unit)
            withTimeout(10000) { returned.await() }
            // Resume of the production analysis is queued on main before this barrier.
            instrumentation.runOnMainSync { }
            instrumentation.waitForIdleSync()
            assertEquals(current, model.plans.value.single())
            assertEquals(current.toEntity(), database.weatherDao().getTravelPlanByIdRaw(plan.id))
        } finally {
            instrumentation.runOnMainSync { store.clear() }
            modelJob?.join()
            database.close()
        }
    }
    @Test fun oldWaitingResponsePreservesEditedRoomAndScreenState() = lateAnalysis("waiting")
    @Test fun oldFailurePreservesEditedRoomAndScreenState() = lateAnalysis("failure")
    @Test fun oldSuccessfulResponseCannotPersistOverEditedRevision() = lateAnalysis("ready")
}
