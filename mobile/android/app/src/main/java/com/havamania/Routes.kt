package com.havamania

import java.net.URLEncoder

object Routes {
    // Auth Screens
    const val AUTH_WELCOME = "auth_welcome"
    const val LOGIN = "auth_login"
    const val REGISTER = "auth_register"
    const val FORGOT_PASSWORD = "auth_forgot_password"

    const val ACCOUNT_LOADING = "account_loading"

    // Root Tabs
    const val WEATHER_ROOT = "root_weather"
    const val CALENDAR_ROOT = "root_calendar"
    const val AI_ROOT = "root_ai"
    const val PROFILE_ROOT = "root_profile"

    // Sub Screens
    const val CITIES = "sub_cities"
    const val AI_HISTORY = "sub_ai_history"
    const val AI_HISTORY_DETAIL = "sub_ai_history_detail/{itemId}"
    const val EDIT_PROFILE = "sub_edit_profile"
    const val SETTINGS = "sub_settings"
    const val PERSONALIZATION = "sub_personalization"
    const val NOTIFICATION_CENTER = "sub_notification_center"
    const val SMART_ALERTS = "sub_smart_alerts"

    // Akıllı Güzergâh Hava Durumu — tripId argümanı ile
    const val ROUTE_WEATHER = "sub_route_weather/{tripId}"
    fun routeWeather(tripId: String) = "sub_route_weather/${encodeTripId(tripId)}"

    internal fun calendarTrip(tripId: String) = "$CALENDAR_ROOT?focusId=${encodeTripId(tripId)}"

    internal fun createTravelPlan(city: String, date: String?): String = buildString {
        append("$CALENDAR_ROOT?focusId=NEW&city=${encodeTripId(city)}")
        if (!date.isNullOrBlank()) append("&date=${encodeTripId(date)}")
    }

    private fun encodeTripId(tripId: String) = URLEncoder.encode(tripId, "UTF-8").replace("+", "%20")
}
