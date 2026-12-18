package com.havamania

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Production delivery + both real Room databases; native publishing is counted, never posted. */
class TripNotificationPublicationDeviceTest {
    private fun fixture(change: String) = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        check(context.packageName == "com.havamania.qa.lifecycle")
        val weather = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        val inbox = Room.inMemoryDatabaseBuilder(context, NotificationDatabase::class.java).build()
        try {
            val trips = weather.weatherDao()
            val notifications = inbox.notificationDao()
            val date = LocalDate.now().plusDays(2)
            val plan = TravelPlan(id = "trip", userId = "A", city = "Ankara", startDate = date, endDate = date,
                departureTime = "09:00")
            trips.saveLocalTrip(plan.toEntity())
            val source = trips.getTravelPlanByIdRaw(plan.id)!!.toDomain()
            val item = NotificationItem(id = "forecast-A", userId = "A", relatedTripId = plan.id, deduplicationKey = "route-A")
            val other = NotificationItem(id = "forecast-B", userId = "B", deduplicationKey = "route-B")
            assertTrue(notifications.reserveForDelivery(other) > 0)
            notifications.completeDelivery("B", other.id)
            var posts = 0
            val result = deliverLocalNotification(item, reserve = {
                val claim = notifications.reserveForDelivery(it)
                assertTrue(claim > 0)
                assertTrue(notifications.ownsPendingDelivery("A", item.id))
                assertNull(notifications.getVisibleNotification("A", item.id))
                when (change) {
                    "edit" -> trips.saveLocalTrip(source.copy(departureTime = "18:30", userNote = "Yeni not").toEntity())
                    "archive" -> trips.saveLocalTrip(source.copy(isArchived = true).toEntity())
                    "delete" -> trips.enqueueTripDeletion(TripDeletionRequest("A", source.id))
                    "missing" -> trips.deleteTravelPlan(source.id, "A")
                }
                claim
            }, delete = notifications::delete,
                complete = { notifications.completeDelivery(it.userId, it.id) }) {
                val allowed = notifications.ownsPendingDelivery(it.userId, it.id) &&
                    isCurrentTripNotification(trips.getTravelPlanByIdRaw(source.id)?.toDomain(), it.userId,
                        source.id, source.updatedAt, trips.hasTripDeletion(it.userId, source.id))
                if (allowed) posts++
                allowed
            }
            assertFalse(notifications.hasPendingDelivery(item.id))
            assertEquals(1, notifications.getTotalCountFirst("B"))
            assertNotNull(notifications.getVisibleNotification("B", other.id))
            if (change == "none") {
                assertEquals(LocalNotificationDelivery.POSTED, result)
                assertEquals(1, posts)
                assertNotNull(notifications.getVisibleNotification("A", item.id))
                assertEquals(LocalNotificationDelivery.ALREADY_RECORDED, deliverLocalNotification(item,
                    { notifications.reserveForDelivery(it) }, notifications::delete) { fail("Duplicate native post"); true })
            } else {
                assertEquals(LocalNotificationDelivery.SKIPPED, result)
                assertEquals(0, posts)
                assertEquals(0, notifications.getTotalCountFirst("A"))
                assertFalse(notifications.existsWithKey("A", "route-A"))
                if (change == "edit") assertEquals("18:30", trips.getTravelPlanByIdRaw(source.id)!!.departureTime)
            }
        } finally { inbox.close(); weather.close() }
    }
    @Test fun changedTripReleasesReservationWithoutPublishing() = fixture("edit")
    @Test fun archivedTripReleasesReservationWithoutPublishing() = fixture("archive")
    @Test fun deletionMarkerReleasesReservationWithoutPublishing() = fixture("delete")
    @Test fun missingTripReleasesReservationWithoutPublishing() = fixture("missing")
    @Test fun unchangedTripPublishesOnceAndPreservesOtherOwner() = fixture("none")
}
