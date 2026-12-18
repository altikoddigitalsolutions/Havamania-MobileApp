package com.havamania

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class RouteAccountIsolationDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun main(block: () -> Unit) = instrumentation.runOnMainSync(block)
    private suspend fun waitFor(condition: () -> Boolean) = withTimeout(10000) { while (!condition()) delay(20) }
    private fun plan(owner: String) = TravelPlan(id = "route", userId = owner, city = "Ankara-$owner",
        startDate = LocalDate.now().plusDays(2), endDate = LocalDate.now().plusDays(3))
    private fun model(app: Application, auth: FirebaseAuth, store: ViewModelStore,
        origins: AtomicInteger = AtomicInteger(), source: (String, String) -> Flow<TravelPlan?>): TravelRouteViewModel {
        lateinit var result: TravelRouteViewModel
        main { result = TravelRouteViewModel(app, source, auth, deviceOrigin = { origins.incrementAndGet(); null }); store.put("route", result) }
        return result
    }
    private suspend fun fixture(test: suspend (Application, FirebaseAuth, ViewModelStore) -> Unit) {
        assumeTrue(InstrumentationRegistry.getArguments().getString("firebaseEmulatorContract") == "true")
        val app = instrumentation.targetContext.applicationContext as Application
        check(app.packageName == "com.havamania.qa.lifecycle")
        check(FirebaseApp.getInstance().options.projectId == "demo-havamania-audit")
        check(FirebaseAuth.getInstance().currentUser == null)
        val named = FirebaseApp.initializeApp(app, FirebaseOptions.Builder().setProjectId("demo-havamania-audit")
            .setApplicationId("1:1234567890:android:0000000000000000").setApiKey("fake-emulator-api-key").build(), "route-account-${UUID.randomUUID()}")
        val auth = FirebaseAuth.getInstance(named).apply { useEmulator("127.0.0.1", 9096) }
        val store = ViewModelStore()
        try { withTimeout(60000) { auth.signInAnonymously().await(); test(app, auth, store) } }
        finally { main { store.clear() }; auth.signOut(); named.delete() }
    }
    @Test fun initialAuthCallbackDoesNotDiscardCurrentTrip() = runBlocking { fixture { app, auth, store ->
        val owner = auth.currentUser!!.uid
        val model = model(app, auth, store) { _, _ -> flowOf(plan(owner)) }
        main { model.loadTrip("route") }
        waitFor { model.trip.value?.userId == owner }
        val observed = CompletableDeferred<Unit>()
        val listener = FirebaseAuth.AuthStateListener { observed.complete(Unit) }
        main { auth.addAuthStateListener(listener) }
        try { observed.await(); main { assertEquals(owner, model.trip.value?.userId); assertFalse(model.tripMissing.value) } }
        finally { auth.removeAuthStateListener(listener) }
    } }
    @Test fun logoutAndNextAccountClearTripAndRejectOldSourceUpdates() = runBlocking { fixture { app, auth, store ->
        val first = auth.currentUser!!.uid
        val sources = mutableMapOf<String, MutableStateFlow<TravelPlan?>>()
        val model = model(app, auth, store) { _, owner -> sources.getOrPut(owner) { MutableStateFlow(plan(owner)) } }
        main { model.loadTrip("route") }
        waitFor { model.trip.value?.userId == first }
        main { auth.signOut() }
        waitFor { model.trip.value == null && model.tripMissing.value }
        main {
            assertNull(model.routeState.value); assertTrue(model.waypoints.value.isEmpty())
            assertNull(model.startWeather.value); assertNull(model.endWeather.value)
            assertNull(model.departureMillis.value); assertFalse(model.isAnalyzing.value)
        }
        auth.signInAnonymously().await()
        val second = auth.currentUser!!.uid
        assertNotEquals(first, second)
        main { model.loadTrip("route") }
        waitFor { model.trip.value?.userId == second }
        main { sources.getValue(first).value = plan(first).copy(userNote = "Late A result") }
        instrumentation.waitForIdleSync()
        main { assertEquals(second, model.trip.value?.userId); assertNull(model.trip.value?.userNote) }
    } }
    @Test fun wrongOwnerOrRecordFromSourceCannotBecomeVisibleOrStartRoute() = runBlocking { fixture { app, auth, store ->
        val owner = auth.currentUser!!.uid
        val origins = AtomicInteger()
        val source = MutableStateFlow<TravelPlan?>(plan("other-owner"))
        val model = model(app, auth, store, origins) { _, _ -> source }
        main { model.loadTrip("route") }
        waitFor { model.tripMissing.value }
        assertNull(model.trip.value); assertEquals(0, origins.get())
        main { source.value = plan(owner).copy(id = "another-trip"); model.loadTrip("route") }
        waitFor { model.tripMissing.value }
        assertNull(model.trip.value); assertEquals(0, origins.get())
    } }
}
