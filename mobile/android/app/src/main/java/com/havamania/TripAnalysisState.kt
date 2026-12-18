package com.havamania

/** Late analysis may update only the exact account and revision it started from. */
internal fun TravelPlan.matchesAnalysisSource(source: TravelPlan): Boolean =
    id == source.id && userId == source.userId && updatedAt == source.updatedAt

internal fun updateTripAnalysisState(plans: List<TravelPlan>, source: TravelPlan,
    update: (TravelPlan) -> TravelPlan): List<TravelPlan> =
    plans.map { if (it.matchesAnalysisSource(source)) update(it) else it }
