package com.havamania

import org.junit.Assert.*
import org.junit.Test

class TripAnalysisStateTest {
    private val source = TravelPlan(id = "trip", userId = "A", city = "Ankara", updatedAt = 10,
        departureTime = "09:00", userNote = "İlk not",
        startDate = java.time.LocalDate.of(2026, 12, 20), endDate = java.time.LocalDate.of(2026, 12, 21))

    @Test fun lateWaitingResponseCannotRestoreOldDepartureOrNote() {
        val edited = source.copy(updatedAt = 11, departureTime = "18:30", userNote = "Yeni not")
        val result = updateTripAnalysisState(listOf(edited), source) { source.copy(isAnalyzing = false) }
        assertEquals(listOf(edited), result)
    }
    @Test fun staleFailureCannotClearNewRevisionAnalysisIndicator() {
        val current = source.copy(updatedAt = 11, isAnalyzing = true)
        assertEquals(listOf(current), updateTripAnalysisState(listOf(current), source) { it.copy(isAnalyzing = false) })
    }
    @Test fun foreignAccountAndDeletedTripCannotBeUpdatedOrRecreated() {
        val foreign = source.copy(userId = "B")
        assertEquals(listOf(foreign), updateTripAnalysisState(listOf(foreign), source) { source })
        assertTrue(updateTripAnalysisState(emptyList(), source) { source }.isEmpty())
        assertFalse(foreign.matchesAnalysisSource(source))
    }
    @Test fun currentResultUpdatesOnlyItsOwnTripAndPreservesCurrentFields() {
        val current = source.copy(isAnalyzing = true)
        val other = source.copy(id = "other", isAnalyzing = true)
        assertEquals(listOf(current.copy(isAnalyzing = false), other),
            updateTripAnalysisState(listOf(current, other), source) { it.copy(isAnalyzing = false) })
        assertTrue(current.matchesAnalysisSource(source))
    }
}
