package com.havamania

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.havamania.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class TripReturnNavigationDeviceTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var nav: NavHostController
    private fun content() {
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.LIGHT)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) {
                MaterialTheme {
                    nav = rememberNavController()
                    NavHost(nav, startDestination = Routes.WEATHER_ROOT) {
                        composable(Routes.WEATHER_ROOT) { Text("Hava kökü") }
                        composable(Routes.AI_ROOT) { Text("Asistan kökü") }
                        composable(Routes.PROFILE_ROOT) { Text("Profil kökü") }
                        composable("${Routes.CALENDAR_ROOT}?focusId={focusId}&city={city}&date={date}",
                            listOf("focusId", "city", "date").map { name ->
                                navArgument(name) { type = NavType.StringType; nullable = true; defaultValue = null }
                            }) { Text("Seyahat listesi") }
                        composable(Routes.ROUTE_WEATHER, listOf(navArgument("tripId") { type = NavType.StringType })) { source ->
                            RouteErrorState("Seyahat bulunamadı", onRetry = {}, missingTrip = true,
                                onPickOrigin = { nav.returnToTripList(source) })
                        }
                    }
                }
            }
        }
    }
    private fun assertListAndBackToWeather(stale: NavBackStackEntry) {
        compose.runOnIdle {
            assertEquals("Unexpected restored destination: ${nav.currentDestination?.route}",
                Routes.CALENDAR_ROOT, nav.currentDestination?.route?.substringBefore('?'))
        }
        compose.onNodeWithText("Seyahat listesi").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(Routes.CALENDAR_ROOT, nav.currentDestination?.route?.substringBefore('?'))
            assertNull(nav.currentBackStackEntry?.arguments?.getString("focusId"))
            assertEquals(Routes.WEATHER_ROOT, nav.previousBackStackEntry?.destination?.route)
            assertFalse(nav.returnToTripList(stale))
            assertTrue(nav.popBackStack())
            assertEquals(Routes.WEATHER_ROOT, nav.currentDestination?.route)
        }
    }
    @Test fun missingTripButtonOpensFreshListAndBackCannotReturnToInvalidRoute() {
        content()
        lateinit var stale: NavBackStackEntry
        compose.runOnIdle {
            nav.navigate(Routes.calendarTrip("deleted-trip"))
            nav.navigate(Routes.routeWeather("deleted-trip"))
            stale = requireNotNull(nav.currentBackStackEntry)
        }
        compose.onNodeWithText("Seyahatlere dön").performClick()
        assertListAndBackToWeather(stale)
    }
    @Test fun notificationRouteCanReturnToListWithoutPreviousCalendarEntry() {
        content()
        lateinit var stale: NavBackStackEntry
        compose.runOnIdle {
            nav.navigate(Routes.routeWeather("notification-trip"))
            stale = requireNotNull(nav.currentBackStackEntry)
        }
        compose.onNodeWithText("Seyahatlere dön").performClick()
        assertListAndBackToWeather(stale)
    }
    @Test fun savedCalendarRouteIsNotRestoredByExplicitReturnOrLaterTabSwitch() {
        content()
        lateinit var stale: NavBackStackEntry
        compose.runOnIdle {
            nav.navigate(Routes.calendarTrip("old-trip"))
            nav.navigate(Routes.routeWeather("old-trip"))
            nav.navigate(Routes.WEATHER_ROOT) { accountTabOptions(Routes.WEATHER_ROOT) }
            nav.navigate(Routes.AI_ROOT) { accountTabOptions(Routes.AI_ROOT) }
            nav.navigate(Routes.routeWeather("missing-trip"))
            stale = requireNotNull(nav.currentBackStackEntry)
        }
        compose.onNodeWithText("Seyahatlere dön").performClick()
        compose.onNodeWithText("Seyahat listesi").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(Routes.CALENDAR_ROOT, nav.currentDestination?.route?.substringBefore('?'))
            nav.navigate(Routes.WEATHER_ROOT) { accountTabOptions(Routes.WEATHER_ROOT) }
            nav.navigate(Routes.CALENDAR_ROOT) { accountTabOptions(Routes.CALENDAR_ROOT) }
        }
        assertListAndBackToWeather(stale)
    }
    @Test fun profileTripListActionDiscardsPreviouslySavedTripFocus() {
        content()
        lateinit var stale: NavBackStackEntry
        compose.runOnIdle {
            nav.navigate(Routes.calendarTrip("old-focused-trip"))
            nav.navigate(Routes.routeWeather("old-focused-trip"))
            nav.navigate(Routes.WEATHER_ROOT) { accountTabOptions(Routes.WEATHER_ROOT) }
            nav.navigate(Routes.PROFILE_ROOT) { accountTabOptions(Routes.PROFILE_ROOT) }
            stale = requireNotNull(nav.currentBackStackEntry)
            assertTrue(nav.returnToTripList(stale))
        }
        assertListAndBackToWeather(stale)
    }
}
