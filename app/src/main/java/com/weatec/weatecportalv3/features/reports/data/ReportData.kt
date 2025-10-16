package com.weatec.weatecportalv3.features.reports.data

import com.google.gson.annotations.SerializedName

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