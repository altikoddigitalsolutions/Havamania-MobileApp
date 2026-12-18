package com.havamania

import java.time.LocalDateTime
import org.junit.Assert.*
import org.junit.Test

class TravelDepartureTimeTest {
    private val now = LocalDateTime.of(2026, 12, 10, 10, 30)
    private val plan = TravelPlan(id = "trip", userId = "A", city = "Ankara", startDate = now.toLocalDate().plusDays(1),
        endDate = now.toLocalDate().plusDays(2), userNote = "Notum", originCity = "Bursa", weatherSummary = "Günlük hava",
        routeWeatherSummary = "Eski rota", lastRouteAnalysisAt = 123)
    private fun edit(p: TravelPlan, time: String?) = changedDepartureTime(p, p.departureTime, p.startDate, time, now)
    private fun rejected(block: () -> Unit) { try { block(); fail("Expected rejection") } catch (_: IllegalArgumentException) {} }
    @Test fun addingTimePreservesFieldsAndInvalidatesOnlyTheRoute() {
        val updated = edit(plan, "09:45")
        assertEquals(plan.copy(departureTime = "09:45", routeWeatherSummary = null, lastRouteAnalysisAt = null), updated)
    }
    @Test fun timeCanBeChangedRemovedAndCanonicalized() {
        val added = edit(plan, "9:5")
        assertEquals("09:05", added.departureTime)
        assertEquals("18:30", edit(added, "18:30").departureTime)
        assertNull(edit(added, null).departureTime)
    }
    @Test fun staleTimeOrDateCannotOverwriteAnotherEdit() {
        rejected { changedDepartureTime(plan.copy(departureTime = "11:00"), null, plan.startDate, "12:00", now) }
        rejected { changedDepartureTime(plan.copy(startDate = plan.startDate.plusDays(1)), null, plan.startDate, "12:00", now) }
    }
    @Test fun invalidAndPastTimesAreRejected() {
        listOf("24:00", "12:60", "bad", "").forEach { time -> rejected { edit(plan, time) } }
        val today = plan.copy(startDate = now.toLocalDate())
        rejected { edit(today, "09:00") }
        assertEquals("11:00", edit(today, "11:00").departureTime)
    }
    @Test fun archivedAndPastDeparturesCannotBeEdited() {
        rejected { edit(plan.copy(isArchived = true), "12:00") }
        rejected { edit(plan.copy(startDate = now.toLocalDate().minusDays(1)), null) }
    }
    @Test fun unchangedTimeDoesNotClearValidRouteData() {
        val existing = plan.copy(departureTime = "12:00")
        assertEquals(existing, edit(existing, "12:00"))
    }
}
