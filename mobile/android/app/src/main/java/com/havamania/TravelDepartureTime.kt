package com.havamania

import java.time.LocalDate
import java.time.LocalDateTime

/** Edit only the departure time; keep the latest record's other fields and daily forecast. */
internal fun changedDepartureTime(plan: TravelPlan, expectedTime: String?, expectedDate: LocalDate,
    time: String?, now: LocalDateTime = LocalDateTime.now()): TravelPlan {
    require(plan.departureTime == expectedTime && plan.startDate == expectedDate) {
        "Seyahat başka bir işlemle değişti. Pencereyi kapatıp yeniden açın."
    }
    require(!plan.isArchived && !plan.startDate.isBefore(now.toLocalDate())) { "Geçmiş veya arşivlenmiş seyahatin çıkış saati değiştirilemez." }
    val parsed = parseDepartureTime(time)
    require(time == null || parsed != null) { "Geçerli bir saat seçin." }
    require(parsed == null || plan.startDate.atTime(parsed).isAfter(now)) { "Yola çıkış için ileri bir saat seçin." }
    return invalidateChangedTripForecast(plan, plan.copy(departureTime = parsed?.toString()))
}
