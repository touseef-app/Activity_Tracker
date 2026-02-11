package com.weatec.weatecportalv3.features.reports.data

import androidx.compose.ui.graphics.Color
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ReportData(
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("count")
    val count: Int? = null,
    @SerializedName("code")
    val code: String? = null,
    @SerializedName("shortName")
    val shortName: String? = null,
    @SerializedName("eventcount")
    val eventCount: Int? = null,
    @SerializedName("incidentcount")
    val incidentCount: Int? = null,
    @SerializedName("percentage")
    val percentage: Double? = null,
)
fun ReportData.toIncidentCountReportItem(): IncidentCountReportItem {
    val statsColorMap = mapOf(
        "eventCount" to Color(0xFF4E79A7),
        "incidentCount" to Color(0xFFF28E2B),
        "incidentClosedByWmrcCount" to Color(0xFF59A14F),
        "incidentClosedByDeaconCount" to Color(0xFFE15759)
    )

    val color = statsColorMap[code] ?: Color.Gray

    return IncidentCountReportItem(
        name = name ?: "",
        count = count ?: 0,
        code = code ?: "",
        shortName = shortName ?: "",
        eventCount = eventCount ?: 0,
        incidentCount = incidentCount ?: 0,
        percentage = percentage ?: 0.0,
        color = color,
        enabled = true
    )
}

data class IncidentCountReportItem(
    val name: String?,
    val count: Int,
    val code: String?,
    val shortName: String?,
    val eventCount: Int?,
    val incidentCount: Int?,
    val percentage: Double?,
    val color: Color,
    var enabled: Boolean = true
)
