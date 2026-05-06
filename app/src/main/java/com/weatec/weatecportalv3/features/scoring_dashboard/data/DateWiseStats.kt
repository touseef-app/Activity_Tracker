package com.weatec.weatecportalv3.features.scoring_dashboard.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class DateWiseStats(
    @SerializedName("datewise_stats")
    val stats: List<DateWiseStatsData> = emptyList()
)
@Serializable
data class DateWiseStatsData(
    @SerializedName("total_events_fetched")
    val totalEventsFetched: Int? = null,

    @SerializedName("total_inserted_events")
    val totalInsertedEvents: Int? = null,

    @SerializedName("ignored_events")
    val ignoredEvents: Int? = null,

    @SerializedName("failed_events")
    val failedEvents: Int? = null,

    @SerializedName("date")
    val date: String? = null,

)