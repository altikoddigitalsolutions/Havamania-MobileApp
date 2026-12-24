package com.havamania

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.auth.FirebaseAuth
import com.havamania.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SuggestedTravelFormDeviceTest {
    @get:Rule val compose = createComposeRule()
    private fun fixture(date: String, test: (StateRestorationTester) -> Unit) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        check(app.packageName == "com.havamania.qa.lifecycle")
        check(FirebaseAuth.getInstance().currentUser == null)
        val database = Room.inMemoryDatabaseBuilder(app, WeatherDatabase::class.java).build()
        val store = ViewModelStore()
        lateinit var model: TravelViewModel
        var job: Job? = null
        compose.runOnIdle {
            model = TravelViewModel(app, database, { emptyList() }, object : NetworkMonitor { override val isOnline = flowOf(false) })
            store.put("travel", model); job = model.viewModelScope.coroutineContext[Job]
        }
        try {
            val restoration = StateRestorationTester(compose)
            restoration.setContent {
                val colors = ThemeFactory.createColors(AppTheme.LIGHT)
                CompositionLocalProvider(LocalHavamaniaColors provides colors,
                    LocalHavamaniaTypography provides ThemeFactory.createTypography(colors),
                    LocalTravelGuideRefresher provides { _, _, _ -> }) {
                    ProvideResponsiveLayout { MaterialTheme {
                        TravelPlannerScreen(model, initialCity = "İzmir", initialStartDate = date, onBack = {})
                    } }
                }
            }
            test(restoration)
        } finally {
            compose.runOnIdle { store.clear() }
            runBlocking { withTimeout(10000) { job?.join() } }
            database.close()
        }
    }
    @Test fun validAssistantPrefillKeepsExactDateAndEditedDraftOnRestore() {
        val date = LocalDate.now().plusDays(3)
        fixture(date.toString()) { restoration ->
            compose.onNodeWithText("Yeni Seyahat").assertIsDisplayed()
            val label = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR")))
            compose.onAllNodesWithText(label).assertCountEquals(2)
            compose.onNode(hasSetTextAction() and hasText("İzmir")).performTextReplacement("Korunan şehir taslağı")
            restoration.emulateSavedInstanceStateRestore()
            compose.onNode(hasSetTextAction() and hasText("Korunan şehir taslağı")).assertExists()
            compose.onAllNodesWithText(label).assertCountEquals(2)
        }
    }
    @Test fun invalidAssistantDateShowsExplanationWithoutOpeningWrongDay() {
        fixture("2026-02-30") {
            compose.onNodeWithText(INVALID_SUGGESTED_TRAVEL_DATE).assertIsDisplayed()
            compose.onNodeWithText("Yeni Seyahat").assertDoesNotExist()
        }
    }
    @Test fun pastAssistantDateDoesNotSilentlyOpenToday() {
        fixture(LocalDate.now().minusDays(1).toString()) {
            compose.onNodeWithText(INVALID_SUGGESTED_TRAVEL_DATE).assertIsDisplayed()
            compose.onNodeWithText("Yeni Seyahat").assertDoesNotExist()
        }
    }
}
