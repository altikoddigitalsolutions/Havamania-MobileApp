package com.havamania

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface WeatherApiService {
    /** Resolve the departure location's timezone without borrowing the destination or device zone. */
    @GET("v1/forecast")
    suspend fun getLocationTimezone(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("timezone") timezone: String = "auto",
        @Query("hourly") hourly: String = "temperature_2m",
        @Query("forecast_days") days: Int = 1
    ): LocationTimezoneResponse

    @GET("v1/forecast")
    suspend fun getFullWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,wind_gusts_10m,wind_direction_10m,surface_pressure,visibility,dew_point_2m,precipitation,cloud_cover,uv_index",
        @Query("hourly") hourly: String = "temperature_2m,weather_code,precipitation_probability",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,uv_index_max,sunrise,sunset,wind_speed_10m_max,wind_gusts_10m_max",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") days: Int = 10,
        @Query("wind_speed_unit") speedUnit: String = "kmh"
    ): OpenMeteoResponse

    /** Güzergâh noktası için zengin saatlik veri (hissedilen, rüzgar, nem dahil). */
    @GET("v1/forecast")
    suspend fun getRouteHourly(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("hourly") hourly: String = "temperature_2m,apparent_temperature,weather_code,precipitation_probability,wind_speed_10m,relative_humidity_2m,is_day,wind_gusts_10m",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") days: Int = 14,
        @Query("wind_speed_unit") speedUnit: String = "kmh"
    ): RouteForecastResponse

    /** Birden fazla nokta için toplu hava durumu verisi çekme (Güzergâh optimizasyonu). */
    @GET("v1/forecast")
    suspend fun getBatchRouteHourly(
        @Query("latitude") lats: String,
        @Query("longitude") lons: String,
        @Query("hourly") hourly: String = "temperature_2m,apparent_temperature,weather_code,precipitation_probability,wind_speed_10m,relative_humidity_2m,is_day,wind_gusts_10m",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") days: Int = 14,
        @Query("wind_speed_unit") speedUnit: String = "kmh"
    ): List<RouteForecastResponse>

    @GET
    suspend fun searchCity(
        @Url url: String = "https://geocoding-api.open-meteo.com/v1/search",
        @Query("name") cityName: String,
        @Query("count") count: Int = 5,
        @Query("language") language: String = "tr",
        @Query("format") format: String = "json",
        @Query("countryCode") countryCode: String? = null
    ): GeocodingResponse
}
