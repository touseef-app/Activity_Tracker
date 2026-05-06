package com.example.activitytracker.domain.model

data class PendingUsageUpload(
    val sessions: List<AppUsageSession>,
    val dailyAggregates: List<AppUsageDaily>
) {
    val isEmpty: Boolean
        get() = sessions.isEmpty() && dailyAggregates.isEmpty()
}
