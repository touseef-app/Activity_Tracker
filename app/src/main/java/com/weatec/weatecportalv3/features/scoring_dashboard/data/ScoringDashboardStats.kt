package com.weatec.weatecportalv3.features.scoring_dashboard.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ScoringDashboardStats(
    @SerializedName("behind")
    val behind: String? = null,

    @SerializedName("start_time")
    val startTime: String? = null,

    @SerializedName("end_time")
    val endTime: String? = null,

    @SerializedName("stats")
    val stats: StatsRoot? = null
)

@Serializable
data class StatsRoot(
    @SerializedName("SA")
    val sa: Stats? = null,
    @SerializedName("Everaccountable")
    val everAccountable: Stats? = null,
    @SerializedName("ALL")
    val all: Stats? = null,
)

@Serializable
data class Stats(
    @SerializedName("last_1_hour")
    val last1Hour: TimeStats? = null,

    @SerializedName("last_6_hours")
    val last6Hours: TimeStats? = null,

    @SerializedName("last_24_hours")
    val last24Hours: TimeStats? = null,

    @SerializedName("today")
    val today: TimeStats? = null,

    @SerializedName("yesterday")
    val yesterday: TimeStats? = null
)

@Serializable
data class LookupData(
    val total: Int? = null,
    val fromApi: Int? = null,
    val fromCache: Int? = null,
    val failed: Int? = null,
)

@Serializable
data class TimeStats(
    @SerializedName("total_events_fetched")
    val totalEventsFetched: Int? = null,

    @SerializedName("total_inserted_events")
    val totalInsertedEvents: Int? = null,

    @SerializedName("ignored_events")
    val ignoredEvents: Int? = null,

    @SerializedName("failed_events")
    val failedEvents: Int? = null,

    @SerializedName("total_app_activity")
    val totalAppActivity: Int? = null,

    @SerializedName("inserted_app_activity")
    val insertedAppActivity: Int? = null,

    @SerializedName("total_screenshot_only")
    val totalScreenshotOnly: Int? = null,

    @SerializedName("inserted_screenshot_only")
    val insertedScreenshotOnly: Int? = null,

    @SerializedName("total_visited_url")
    val totalVisitedUrl: Int? = null,

    @SerializedName("inserted_visited_url")
    val insertedVisitedUrl: Int? = null,

    @SerializedName("total_search_result_url")
    val totalSearchResultUrl: Int? = null,

    @SerializedName("inserted_search_result_url")
    val insertedSearchResultUrl: Int? = null,

    @SerializedName("total_app_report")
    val totalAppReport: Int? = null,

    @SerializedName("inserted_app_report")
    val insertedAppReport: Int? = null,

    @SerializedName("total_system_event")
    val totalSystemEvent: Int? = null,

    @SerializedName("inserted_system_event")
    val insertedSystemEvent: Int? = null,

    @SerializedName("total_device_state")
    val totalDeviceState: Int? = null,

    @SerializedName("inserted_device_state")
    val insertedDeviceState: Int? = null,

    @SerializedName("Total_sa1")
    val totalSa1: Int? = null,
    @SerializedName("Total_sa2")
    val totalSa2: Int? = null,
    @SerializedName("Total_zevelo")
    val totalZevelo: Int? = null,

    @SerializedName("categorization_sa1_success")
    val categorizationSa1Success: Int? = null,
    @SerializedName("categorization_sa2_success")
    val categorizationSa2Success: Int? = null,
    @SerializedName("categorization_zevelo_success")
    val categorizationZeveloSuccess: Int? = null,

    @SerializedName("categorization_db_sa1_success")
    val categorizationDbSa1Success: Int? = null,
    @SerializedName("categorization_db_sa2_success")
    val categorizationDbSa2Success: Int? = null,
    @SerializedName("categorization_db_zevelo_success")
    val categorizationDbZeveloSuccess: Int? = null,

    @SerializedName("categorization_sa1_failed")
    val categorizationSa1Failed: Int? = null,
    @SerializedName("categorization_sa2_failed")
    val categorizationSa2Failed: Int? = null,
    @SerializedName("categorization_zevelo_failed")
    val categorizationZeveloFailed: Int? = null,
)