package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

/** Real QA Room observer and production model, controlled route service, no user account or network. */
class RouteRoomChangeDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)
    private suspend fun waitFor(condition: () -> Boolean) = withTimeout(10000) { while (!condition()) delay(20) }
    private suspend fun fixture(provider: RouteProvider, test: suspend (TravelRouteViewModel, WeatherDao, TravelPlan) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        check(FirebaseAuth.getInstance().currentUser == null)
        val dao = WeatherDatabase.getDatabase(app).weatherDao()
        val store = ViewModelStore()
        val date = LocalDate.now().plusDays(2)
        val plan = TravelPlan(id = "room-route-${UUID.randomUUID()}", city = "Ankara", latitude = 39.9, longitude = 32.8,
            originLatitude = 41.0, originLongitude = 29.0, startDate = date, endDate = date.plusDays(1))
        var modelJob: Job? = null
        try {
            dao.saveLocalTrip(plan.toEntity())
            val source = dao.getTravelPlanByIdRaw(plan.id)!!.toDomain()
            lateinit var model: TravelRouteViewModel
            main {
                model = TravelRouteViewModel(app, routeProvider = provider,
                    deviceOrigin = { error("Selected origin must not use GPS") })
                store.put("route", model)
                modelJob = model.viewModelScope.coroutineContext[Job]
                model.loadTrip(plan.id)
            }
            test(model, dao, source)
        } finally {
            (provider as? RouteLateResultDeviceTest.LateProvider)?.release?.complete(Unit)
            main { store.clear() }
            modelJob?.join()
            dao.deleteTravelPlan(plan.id, "legacy")
        }
    }
    private fun lateResult(delete: Boolean) = runBlocking {
        val provider = RouteLateResultDeviceTest.LateProvider()
        try {
            fixture(provider) { model, dao, source ->
                withTimeout(10000) { provider.entered.await() }
                if (delete) dao.deleteTravelPlan(source.id, source.userId)
                else dao.saveLocalTrip(source.copy(latitude = 40.9).toEntity())
                if (delete) waitFor { model.trip.value == null && model.tripMissing.value }
                else waitFor { model.trip.value?.latitude == 40.9 && model.routeState.value == RouteResult.NoRoute }
                provider.release.complete(Unit)
                withTimeout(10000) { provider.finished.await() }
                main { }
                instrumentation.waitForIdleSync()
                if (delete) {
                    assertNull(dao.getTravelPlanByIdRaw(source.id))
                    assertNull(model.trip.value); assertNull(model.routeState.value)
                    assertEquals("Seyahat bulunamadı.", model.errorMessage.value)
                    assertEquals(1, provider.calls.get())
                } else {
                    val current = dao.getTravelPlanByIdRaw(source.id)!!
                    assertTrue(current.updatedAt > source.updatedAt)
                    assertEquals(40.9, current.latitude, 0.0)
                    assertEquals(40.9, model.trip.value!!.latitude, 0.0)
                    assertEquals(RouteResult.NoRoute, model.routeState.value)
                    assertEquals(2, provider.calls.get())
                }
                assertTrue(model.waypoints.value.isEmpty()); assertNull(model.departureMillis.value)
            }
        } finally { provider.release.complete(Unit) }
    }
    @Test fun roomDestinationEditRejectsLateOldRoute() = lateResult(false)
    @Test fun roomDeletionRejectsLateOldRoute() = lateResult(true)
    @Test fun roomNoteRevisionKeepsRouteWithoutAnotherServiceCall() = runBlocking {
        val calls = AtomicInteger()
        val provider = object : RouteProvider {
            override suspend fun getRoute(origin: GeoPoint, destination: GeoPoint): RouteResult { calls.incrementAndGet(); return RouteResult.NoRoute }
        }
        fixture(provider) { model, dao, source ->
            waitFor { model.routeState.value == RouteResult.NoRoute }
            assertEquals(1, calls.get())
            dao.saveLocalTrip(source.copy(userNote = "Yeni not").toEntity())
            waitFor { model.trip.value?.userNote == "Yeni not" }
            main { }
            assertTrue(model.trip.value!!.updatedAt > source.updatedAt)
            assertEquals(RouteResult.NoRoute, model.routeState.value)
            assertEquals(1, calls.get())
        }
    }
}
