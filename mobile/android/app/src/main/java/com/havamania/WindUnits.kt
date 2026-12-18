package com.havamania

import androidx.compose.runtime.staticCompositionLocalOf
import com.havamania.ui.theme.WindSpeedUnit
import kotlin.math.roundToInt

internal val LocalWindUnit = staticCompositionLocalOf { WindSpeedUnit.KMH }

/** All models, cached observations and risk thresholds remain in km/h. */
internal fun formatWindSpeed(kmh: Double?, unit: WindSpeedUnit): String {
    if (kmh == null || !kmh.isFinite() || kmh < 0) return "Veri yok"
    val value = when (unit) {
        WindSpeedUnit.KMH -> kmh
        WindSpeedUnit.MPH -> kmh / 1.609344
        WindSpeedUnit.MS -> kmh / 3.6
        WindSpeedUnit.KNOT -> kmh / 1.852
    }
    return "${value.roundToInt()} ${unit.symbol}"
}

private val canonicalWind = Regex("""(?<![\d.,-])(\d+(?:[.,]\d+)?)\s*km/(?:sa|h)(?![\p{L}])""")
/** Presentation only: compatibility with existing generated/cached km/h labels. */
internal fun displayWindUnits(text: String, unit: WindSpeedUnit): String {
    if (unit == WindSpeedUnit.KMH) return text
    return canonicalWind.replace(text) { match ->
        formatWindSpeed(match.groupValues[1].replace(',', '.').toDoubleOrNull(), unit)
    }
}


internal fun weatherDetailWindValue(data: WeatherData, item: WeatherDetailData, unit: WindSpeedUnit): String {
    val raw = when (item.title.trim()) {
        "Rüzgar", "Rüzgâr" -> data.windSpeed
        "Rüzgar Hamlesi", "Rüzgâr Hamlesi" -> data.windGust
        else -> null
    }
    return if (raw != null) formatWindSpeed(raw, unit) else displayWindUnits(item.value, unit)
}
