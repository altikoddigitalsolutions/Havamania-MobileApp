package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class TravelDepartureTimeCallbackDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun lateResult(samePlan: Boolean) {
        val first = TravelPlan(id = "first", userId = "legacy", city = "Ankara",
            startDate = LocalDate.now().plusDays(3), endDate = LocalDate.now().plusDays(3))
        val selected = mutableStateOf<TravelPlan?>(first)
        val callbacks = mutableListOf<(String?) -> Unit>()
        var dismissals = 0
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                selected.value?.let { plan ->
                    TravelDepartureTimeEditor(plan, onDismiss = { dismissals++; selected.value = null },
                        onSave = { _, _, _, result -> callbacks.add(result) })
                }
            }
        }
        compose.onNodeWithText("Kaydet").performClick()
        compose.runOnIdle { assertEquals(1, callbacks.size); selected.value = null }
        compose.waitForIdle()
        compose.runOnIdle { selected.value = if (samePlan) first else first.copy(id = "second", city = "İzmir") }
        compose.onNodeWithText("Yola çıkış saati").assertIsDisplayed()
        compose.runOnIdle { callbacks[0]("Eski işlemin hatası") }
        compose.onNodeWithText("Eski işlemin hatası").assertDoesNotExist()
        compose.runOnIdle { callbacks[0](null); assertEquals(0, dismissals) }
        compose.onNodeWithText("Yola çıkış saati").assertIsDisplayed()
        compose.onNodeWithText("Kaydet").performClick()
        compose.runOnIdle { assertEquals(2, callbacks.size); callbacks[1]("Güncel kayıt hatası") }
        compose.onNodeWithText("Güncel kayıt hatası").assertIsDisplayed()
        compose.onNodeWithText("Kaydet").performClick()
        compose.runOnIdle { assertEquals(3, callbacks.size); callbacks[2](null) }
        compose.onNodeWithText("Yola çıkış saati").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, dismissals) }
    }

    @Test fun removedTripResultCannotDismissAnotherTripEditor() = lateResult(false)
    @Test fun oldResultCannotDismissReopenedEditorForSameTrip() = lateResult(true)
}
