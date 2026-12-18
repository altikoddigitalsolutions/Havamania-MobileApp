package com.havamania

/** Revalidate the source snapshot immediately before a travel notification is posted. */
internal fun isCurrentTripNotification(plan: TravelPlan?, owner: String, tripId: String,
    revision: Long, deletionPending: Boolean): Boolean =
    !deletionPending && plan != null && !plan.isArchived && plan.id == tripId &&
        plan.userId == owner && plan.updatedAt == revision
