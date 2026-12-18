package com.havamania

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Actual launcher Activity in the isolated guest demo package. Never authenticates or writes user data. */
class StartupRecreationDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()
    private fun fixture(rotate: Boolean) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        check(context.packageName == "com.havamania.qa.lifecycle")
        check(FirebaseApp.getInstance().options.projectId == "demo-havamania-audit")
        check(FirebaseAuth.getInstance().currentUser == null)
        ActivityScenario.launch(WeatherPremiumActivity::class.java).use { scenario ->
            if (rotate) scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
            lateinit var before: StartupPresentationViewModel
            compose.waitUntil(15000) {
                compose.mainClock.advanceTimeByFrame()
                scenario.onActivity { before = ViewModelProvider(it)[StartupPresentationViewModel::class.java] }
                before.completed && compose.onAllNodesWithText("Giriş Yap").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText("Giriş Yap").performScrollTo().performClick()
            compose.onNodeWithText("E-posta").assertExists()
            compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("rotation@example.invalid")
            compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("synthetic-password")
            compose.mainClock.autoAdvance = false
            try {
                val directions: List<Int?> = if (rotate) listOf(
                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                ) else listOf(null)
                for (direction in directions) {
                    lateinit var oldActivity: WeatherPremiumActivity
                    scenario.onActivity { oldActivity = it }
                    if (direction != null) {
                        scenario.onActivity {
                            assertEquals(if (direction == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
                                Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE,
                                it.resources.configuration.orientation)
                            it.requestedOrientation = direction
                        }
                        compose.waitUntil(10000) {
                            compose.mainClock.advanceTimeByFrame()
                            var recreated = false
                            scenario.onActivity {
                                recreated = it !== oldActivity && it.resources.configuration.orientation ==
                                    if (direction == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
                                        Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
                            }
                            recreated
                        }
                    } else scenario.recreate()
                    repeat(4) {
                        compose.mainClock.advanceTimeByFrame()
                        compose.onNodeWithTag("startup-splash").assertDoesNotExist()
                    }
                    compose.onAllNodes(hasSetTextAction())[0].assertTextContains("rotation@example.invalid")
                    assertEquals("", compose.onAllNodes(hasSetTextAction())[1].fetchSemanticsNode()
                        .config[androidx.compose.ui.semantics.SemanticsProperties.EditableText].text)
                    scenario.onActivity {
                        assertNotSame(oldActivity, it)
                        val after = ViewModelProvider(it)[StartupPresentationViewModel::class.java]
                        assertSame(before, after)
                        assertTrue(after.completed)
                    }
                }
            } finally { compose.mainClock.autoAdvance = true }
            compose.onNodeWithText("E-posta").assertExists()
            compose.onNodeWithText("Şifre").assertExists()
        }
    }
    @Test fun actualLauncherRecreationKeepsLoginWithoutSplashFrames() = fixture(false)
    @Test fun actualLauncherOrientationChangeKeepsLoginWithoutSplashFrames() = fixture(true)
}
