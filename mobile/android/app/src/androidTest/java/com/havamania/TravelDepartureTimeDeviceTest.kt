package com.havamania

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Real planner + in-memory Room + production mutation; never uses a signed-in account. */
class TravelDepartureTimeDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private fun guard() {
        check(app.packageName == "com.havamania.qa.lifecycle")
        check(FirebaseAuth.getInstance().currentUser == null)
    }
    @Test fun plannerAddsChangesRemovesTimeAndRestoresOpenEditor() {
        guard()
        val database = Room.inMemoryDatabaseBuilder(app, WeatherDatabase::class.java).build()
        val store = ViewModelStore()
        var modelJob: kotlinx.coroutines.Job? = null
        var scenario: ActivityScenario<TravelGuideRecreationTestActivity>? = null
        val date = LocalDate.now().plusDays(3)
        val plan = TravelPlan(id = "quick-time", userId = "legacy", city = "Ankara", latitude = 39.9, longitude = 32.8,
            startDate = date, endDate = date, userNote = "Korunan not", weatherSummary = "Günlük hava",
            routeWeatherSummary = "Eski rota", lastRouteAnalysisAt = 100)
        try {
            runBlocking { database.weatherDao().saveLocalTrip(plan.toEntity()) }
            lateinit var model: TravelViewModel
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                model = TravelViewModel(app, database, { emptyList() }, object : NetworkMonitor { override val isOnline = flowOf(false) })
                store.put("travel", model)
                modelJob = model.viewModelScope.coroutineContext[kotlinx.coroutines.Job]
            }
            TravelGuideRecreationFixture.inputs = TravelGuideRecreationFixture.Inputs(model, plan.id, true)
            val opened = ActivityScenario.launch(TravelGuideRecreationTestActivity::class.java); scenario = opened
            compose.waitUntil(10000) { compose.onAllNodesWithTag("trip-time-${plan.id}").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("trip-time-${plan.id}").performScrollTo().performClick()
            compose.onNodeWithText("Yola çıkış saati").assertIsDisplayed()
            val fields = compose.onAllNodes(hasSetTextAction())
            fields[0].performTextReplacement("09")
            fields[1].performTextReplacement("45")
            opened.recreate()
            compose.onNodeWithText("Yola çıkış saati").assertIsDisplayed()
            compose.onNodeWithText("Kaydet").performClick()
            compose.waitUntil(10000) { model.plans.value.firstOrNull { it.id == plan.id }?.departureTime == "09:45" }
            compose.onNodeWithText("Yola çıkış saati").assertDoesNotExist()
            runBlocking {
                val stored = database.weatherDao().getTravelPlanByIdRaw(plan.id)!!.toDomain()
                assertEquals("Korunan not", stored.userNote)
                assertEquals("Günlük hava", stored.weatherSummary)
                assertNull(stored.routeWeatherSummary)
                assertNull(stored.lastRouteAnalysisAt)
            }
            compose.onNodeWithTag("trip-time-${plan.id}").performScrollTo().performClick()
            compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("18")
            compose.onNodeWithText("Vazgeç").performClick()
            assertEquals("09:45", model.plans.value.single { it.id == plan.id }.departureTime)
            compose.onNodeWithTag("trip-time-${plan.id}").performScrollTo().performClick()
            compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("18")
            compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("30")
            compose.onNodeWithText("Kaydet").performClick()
            compose.waitUntil(10000) { model.plans.value.single { it.id == plan.id }.departureTime == "18:30" }
            compose.onNodeWithTag("trip-time-${plan.id}").performScrollTo().performClick()
            compose.onNodeWithText("Saati kaldır").performScrollTo().performClick()
            compose.waitUntil(10000) { model.plans.value.single { it.id == plan.id }.departureTime == null }
            compose.onNodeWithText("Saat ekle").assertExists()
            opened.recreate()
            compose.onNodeWithText("Saat ekle").assertExists()
            runBlocking { assertNull(database.weatherDao().getTravelPlanByIdRaw(plan.id)!!.departureTime) }
        } finally {
            scenario?.close(); TravelGuideRecreationFixture.inputs = null
            InstrumentationRegistry.getInstrumentation().runOnMainSync { store.clear() }
            runBlocking { modelJob?.join() }
            database.close()
        }
    }
    @Test fun atomicTimeEditQueuesUploadAndRejectsStaleOrForeignWrites() = runBlocking {
        guard()
        val database = Room.inMemoryDatabaseBuilder(app, WeatherDatabase::class.java).build()
        try {
            val dao = database.weatherDao()
            val date = LocalDate.now().plusDays(3)
            val plan = TravelPlan(id = "atomic-time", userId = "A", city = "Ankara", startDate = date, endDate = date)
            dao.saveLocalTrip(plan.toEntity())
            val before = dao.getTravelPlanByIdRaw(plan.id)!!
            dao.acknowledgeTripUpload("A", plan.id, before.updatedAt)
            val changed = changedDepartureTime(before.toDomain(), null, date, "09:45").toEntity()
            val revision = dao.saveTripAnalysisIfVersion(changed, before.updatedAt)
            assertNotNull(revision)
            assertEquals(revision, dao.pendingTripUploadVersion("A", plan.id))
            assertNull(dao.saveTripAnalysisIfVersion(changed.copy(departureTime = "18:00"), before.updatedAt))
            assertNull(dao.saveTripAnalysisIfVersion(changed.copy(userId = "B"), revision!!))
            assertEquals("09:45", dao.getTravelPlanByIdRaw(plan.id)!!.departureTime)
            dao.enqueueTripDeletion(TripDeletionRequest("A", plan.id))
            assertNull(dao.saveTripAnalysisIfVersion(changed, revision))
        } finally { database.close() }
    }
    @Test fun currentGuestCannotEditAnotherOwnersTime() {
        guard()
        val database = Room.inMemoryDatabaseBuilder(app, WeatherDatabase::class.java).build()
        val store = ViewModelStore()
        var modelJob: kotlinx.coroutines.Job? = null
        try {
            val date = LocalDate.now().plusDays(3)
            runBlocking { database.weatherDao().saveLocalTrip(TravelPlan(id = "foreign-time", userId = "A", city = "Ankara", startDate = date, endDate = date).toEntity()) }
            lateinit var job: kotlinx.coroutines.Job
            var error: String? = null
            lateinit var model: TravelViewModel
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                model = TravelViewModel(app, database, { emptyList() }, object : NetworkMonitor { override val isOnline = flowOf(false) })
                store.put("travel", model)
                modelJob = model.viewModelScope.coroutineContext[kotlinx.coroutines.Job]
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                job = model.updateDepartureTime("foreign-time", null, date, "12:00") { error = it }
            }
            runBlocking { job.join() }
            assertNotNull(error)
            runBlocking { assertNull(database.weatherDao().getTravelPlanByIdRaw("foreign-time")!!.departureTime) }
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync { store.clear() }
            runBlocking { modelJob?.join() }
            database.close()
        }
    }
}
