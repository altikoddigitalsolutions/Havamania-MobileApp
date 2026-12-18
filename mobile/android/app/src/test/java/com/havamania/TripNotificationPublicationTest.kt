package com.havamania

import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class TripNotificationPublicationTest {
    private val plan = TravelPlan(id = "trip", userId = "A", city = "Ankara", updatedAt = 10,
        startDate = LocalDate.of(2026, 12, 20), endDate = LocalDate.of(2026, 12, 21))
    private fun allowed(current: TravelPlan? = plan, deleted: Boolean = false) =
        isCurrentTripNotification(current, "A", "trip", 10, deleted)

    @Test fun unchangedSourceMayPublish() { assertTrue(allowed()) }
    @Test fun changedTimeOrNotesRevisionCannotPublishOldSnapshot() {
        assertFalse(allowed(plan.copy(updatedAt = 11, departureTime = "18:30")))
        assertFalse(allowed(plan.copy(updatedAt = 11, userNote = "Yeni not")))
    }
    @Test fun missingDeletedOrArchivedTripCannotPublish() {
        assertFalse(allowed(null)); assertFalse(allowed(deleted = true)); assertFalse(allowed(plan.copy(isArchived = true)))
    }
    @Test fun otherOwnerOrRecordCannotPublish() {
        assertFalse(allowed(plan.copy(userId = "B"))); assertFalse(allowed(plan.copy(id = "other")))
    }
    @Test fun editDuringReservationSkipsPostAndReleasesOwnedReservation() = runBlocking {
        var current = plan
        var posted = false
        var completed = false
        val deleted = mutableListOf<String>()
        val item = NotificationItem(id = "forecast", userId = "A", relatedTripId = plan.id)
        val result = deliverLocalNotification(item,
            reserve = { current = current.copy(updatedAt = 11, departureTime = "18:30"); 1L },
            delete = { owner, ids -> assertEquals("A", owner); deleted.addAll(ids) },
            complete = { completed = true }) {
            if (allowed(current)) { posted = true; true } else false
        }
        assertEquals(LocalNotificationDelivery.SKIPPED, result)
        assertFalse(posted); assertFalse(completed)
        assertEquals(listOf("forecast"), deleted)
    }
}
