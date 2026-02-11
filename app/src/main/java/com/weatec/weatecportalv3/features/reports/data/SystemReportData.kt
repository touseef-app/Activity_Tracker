package com.weatec.weatecportalv3.features.reports.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class SystemReportData(
    @SerializedName("users")
    val users: String? = null,
    @SerializedName("devices")
    val devices: String? = null,
    @SerializedName("urls")
    val urls: String? = null,
    @SerializedName("app_activity")
    val appActivity: String? = null,
    @SerializedName("incidents")
    val incidents: Int? = null,
    @SerializedName("sent_to_local")
    val sentToLocal: String? = null,
    @SerializedName("phonedevices")
    val phoneDevices: String? = null,
    @SerializedName("usagetotal")
    val usageTotal: String? = null,
    @SerializedName("system_report_id")
    val systemReportId: Int? = null,
    @SerializedName("month")
    val month: String? = null,
    @SerializedName("urls_day")
    val urlsDay: Int? = null,
    @SerializedName("percent")
    val percent: Double? = null,
)