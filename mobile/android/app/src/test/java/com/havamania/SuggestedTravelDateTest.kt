package com.havamania

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class SuggestedTravelDateTest {
    private val today = LocalDate.of(2026, 12, 24)
    @Test fun missingDateUsesCalendarToday() {
        for (raw in listOf(null, "", " \t")) assertEquals(today, suggestedTravelDate(raw, today))
    }
    @Test fun validDateAndOuterWhitespaceKeepExactSuggestedDay() {
        assertEquals(today.plusDays(3), suggestedTravelDate("2026-12-27", today))
        assertEquals(today.plusDays(3), suggestedTravelDate(" 2026-12-27 ", today))
    }
    @Test fun malformedAndImpossibleDatesNeverTurnIntoToday() {
        for (raw in listOf("null", "2026-02-30", "27/12/2026", "tomorrow", "2026-12-27&focusId=other"))
            assertNull(suggestedTravelDate(raw, today))
    }
    @Test fun pastDateCannotOpenANewTripOnAnotherDay() {
        assertNull(suggestedTravelDate("2026-12-23", today))
    }
    @Test fun todayRemainsValid() { assertEquals(today, suggestedTravelDate("2026-12-24", today)) }
}
