package com.havamania

import android.content.Context

/** External enrichment used by route analysis; the model owns session and route freshness checks. */
interface RouteAnalysisServices {
    suspend fun timezone(point: GeoPoint): String?
    suspend fun weatherAtBatch(points: List<GeoPoint>, etas: List<Long?>): List<WaypointWeather?>
    suspend fun placeName(point: GeoPoint): String?
}

internal class DefaultRouteAnalysisServices(context: Context) : RouteAnalysisServices {
    private val weather = RouteWeatherProvider()
    private val geocoder = ReverseGeocoder(context.applicationContext)
    override suspend fun timezone(point: GeoPoint): String? =
        NetworkModule.apiService.getLocationTimezone(point.latitude, point.longitude).timezone
    override suspend fun weatherAtBatch(points: List<GeoPoint>, etas: List<Long?>): List<WaypointWeather?> =
        weather.weatherAtBatch(points, etas)
    override suspend fun placeName(point: GeoPoint): String? = geocoder.placeName(point)
}
