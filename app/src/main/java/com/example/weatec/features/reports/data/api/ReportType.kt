package com.example.weatec.features.reports.data.api

import com.google.gson.annotations.SerializedName

data class ReportType(
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("code")
    val code: String? = null,
    @SerializedName("description")
    val description: String? = null,
)