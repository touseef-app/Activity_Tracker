package com.example.weatec.features.reports.data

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
)