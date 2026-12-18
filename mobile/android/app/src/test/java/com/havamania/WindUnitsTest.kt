package com.havamania

import com.havamania.ui.theme.WindSpeedUnit
import org.junit.Assert.*
import org.junit.Test

class WindUnitsTest {
    @Test fun convertsEachUnitFromCanonicalKilometres() {
        assertEquals("19 km/sa", formatWindSpeed(18.52, WindSpeedUnit.KMH))
        assertEquals("10 kn", formatWindSpeed(18.52, WindSpeedUnit.KNOT))
        assertEquals("10 mph", formatWindSpeed(16.09344, WindSpeedUnit.MPH))
        assertEquals("10 m/s", formatWindSpeed(36.0, WindSpeedUnit.MS))
    }
    @Test fun invalidWindIsUnavailableButCalmIsReal() {
        WindSpeedUnit.entries.forEach { unit ->
            listOf(null, -1.0, Double.NaN, Double.POSITIVE_INFINITY).forEach {
                assertEquals("Veri yok", formatWindSpeed(it, unit))
            }
            assertEquals("0 ${unit.symbol}", formatWindSpeed(0.0, unit))
        }
    }
    @Test fun convertsAllCachedValuesIncludingGustAndDecimalComma() {
        assertEquals("Rüzgâr 10 kn; hamle 20 kn.",
            displayWindUnits("Rüzgâr 18,52 km/sa; hamle 37.04 km/h.", WindSpeedUnit.KNOT))
    }
    @Test fun doesNotConvertTwiceOrTouchUnrelatedMeasurements() {
        val text = "10 kn, 5 m/s, 8 mph, 12 km, 3°C, %40"
        assertEquals(text, displayWindUnits(text, WindSpeedUnit.KNOT))
        assertEquals("18.52 km/sa", displayWindUnits("18.52 km/sa", WindSpeedUnit.KMH))
    }
    @Test fun mainScreenPrefersRawValueOverRoundedCachedText() {
        val data = WeatherData(windSpeed = 18.52, details = listOf(WeatherDetailData("Rüzgar", "19 km/sa", "")))
        assertEquals("10 kn", weatherHeroMetrics(data, WindSpeedUnit.KNOT).wind)
        assertEquals(18.52, data.windSpeed!!, 0.0)
    }
    @Test fun legacyMainScreenStillUsesSelectedUnit() {
        val data = WeatherData(details = listOf(WeatherDetailData("Rüzgar", "37.04 km/sa", "")))
        assertEquals("20 kn", weatherHeroMetrics(data, WindSpeedUnit.KNOT).wind)
    }
    @Test fun detailsUseRawSpeedAndGustBeforeRounding() {
        val speed = WeatherDetailData("Rüzgar", "19 km/sa", "")
        val gust = WeatherDetailData("Rüzgar Hamlesi", "37 km/sa", "")
        val data = WeatherData(windSpeed = 18.52, windGust = 37.04)
        assertEquals("10 kn", weatherDetailWindValue(data, speed, WindSpeedUnit.KNOT))
        assertEquals("20 kn", weatherDetailWindValue(data, gust, WindSpeedUnit.KNOT))
        val chill = WeatherDetailData("Rüzgar Soğutma", "Düşük", "")
        assertEquals("Düşük", weatherDetailWindValue(data, chill, WindSpeedUnit.KNOT))
    }
}
