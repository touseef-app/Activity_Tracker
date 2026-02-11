package com.weatec.weatecportalv3.features.dashboard.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 16/06/2025
 */
@Serializable
data class UnreviewedIncidentsReportResponse(
    @SerializedName("chartData")
    val chartData: ChartData? = null,
    @SerializedName("reportData")
    val reportData: IncidentCount? = null,
)


@Serializable
data class ChartData(
    @SerializedName("daySeries")
    val daySeries: List<DaySeries>? = null,
    @SerializedName("monthSeries")
    val monthSeries: List<DaySeries>? = null,
)

@Serializable
data class DaySeries(
    @SerializedName("create_date")
    val createDate: String? = null,
    @SerializedName("processed")
    val processed: Int? = null,
    @SerializedName("processed_average")
    val processedAverage: Int? = null,
)

@Serializable
data class IncidentCount(
    @SerializedName("todayIncidents")
    val todayIncidents: Int? = null,
    @SerializedName("yesterdayIncidents")
    val yesterdayIncidents: Int? = null,
    @SerializedName("last7DaysIncidents")
    val last7DaysIncidents: Int? = null,
    @SerializedName("last30DaysIncidents")
    val last30DaysIncidents: Int? = null,
)