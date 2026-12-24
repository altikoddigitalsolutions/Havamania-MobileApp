package com.havamania

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Missing is optional; malformed or past suggestions must not silently become another day. */
internal fun suggestedTravelDate(raw: String?, today: LocalDate): LocalDate? {
    if (raw.isNullOrBlank()) return today
    val parsed = try { LocalDate.parse(raw.trim()) } catch (_: DateTimeParseException) { return null }
    return parsed.takeUnless { it.isBefore(today) }
}

internal const val INVALID_SUGGESTED_TRAVEL_DATE = "Önerilen tarih geçersiz veya geçmişte. Takvimden yeni bir tarih seçin."
