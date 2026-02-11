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
    val stats: Stats? = null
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
    val insertedDeviceState: Int? = null
)