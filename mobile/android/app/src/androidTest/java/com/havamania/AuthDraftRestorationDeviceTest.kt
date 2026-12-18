package com.havamania

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Synthetic form callbacks; never invokes Firebase or a password-reset API. */
class AuthDraftRestorationDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private fun show(content: @Composable () -> Unit): StateRestorationTester {
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            val colors = ThemeFactory.createColors(AppTheme.LIGHT)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                ProvideResponsiveLayout { MaterialTheme(colorScheme = ThemeManager.getColorScheme(AppTheme.LIGHT)) { content() } }
            }
        }
        return restoration
    }
    private fun field(index: Int) = compose.onAllNodes(hasSetTextAction())[index]
    private fun assertEmpty(index: Int) = assertEquals("", field(index).fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
    @Test fun loginKeepsEmailDropsPasswordAndDoesNotSubmitAfterRestore() {
        var calls = 0
        val restore = show { LoginContent(AuthState.Idle, { _, _ -> calls++ }, {}, {}, {}, {}) }
        field(0).performScrollTo().performTextReplacement("saved@example.invalid")
        field(1).performScrollTo().performTextReplacement("synthetic-password")
        restore.emulateSavedInstanceStateRestore()
        field(0).assertTextContains("saved@example.invalid")
        assertEmpty(1)
        compose.onNode(hasText("GİRİŞ YAP") or hasContentDescription("GİRİŞ YAP")).assertIsNotEnabled()
        compose.runOnIdle { assertEquals(0, calls) }
    }
    @Test fun registrationKeepsNameEmailButDropsSecretsAndTermsWithoutSubmitting() {
        var calls = 0
        val restore = show { RegisterContent(AuthState.Idle, { _, _, _ -> calls++ }, {}, {}, {}) }
        field(0).performScrollTo().performTextReplacement("Test Gezgin")
        field(1).performScrollTo().performTextReplacement("register@example.invalid")
        field(2).performScrollTo().performTextReplacement("synthetic-password")
        field(3).performScrollTo().performTextReplacement("synthetic-password")
        compose.onAllNodes(isToggleable())[0].performScrollTo().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick) { it() }
        restore.emulateSavedInstanceStateRestore()
        field(0).assertTextContains("Test Gezgin")
        field(1).assertTextContains("register@example.invalid")
        assertEmpty(2); assertEmpty(3)
        compose.onAllNodes(isToggleable())[0].assertIsOff()
        compose.onNodeWithText("KAYIT OL").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(0, calls) }
    }
    @Test fun resetKeepsDraftAndDoesNotRepeatAlreadyConfirmedRequest() {
        val state = mutableStateOf<AuthState>(AuthState.Idle)
        var calls = 0
        val restore = show { ForgotPasswordContent(state.value, { calls++; state.value = AuthState.PasswordResetSent }, {}, {}) }
        field(0).performScrollTo().performTextReplacement("reset@example.invalid")
        restore.emulateSavedInstanceStateRestore()
        field(0).assertTextContains("reset@example.invalid")
        compose.onNode(hasText("BAĞLANTI GÖNDER") or hasContentDescription("BAĞLANTI GÖNDER")).performScrollTo().performClick()
        compose.onNodeWithText("E-posta Gönderildi").assertExists()
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("E-posta Gönderildi").assertExists()
        compose.runOnIdle { assertEquals(1, calls) }
    }
}
