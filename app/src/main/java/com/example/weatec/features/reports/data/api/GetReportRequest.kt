package com.example.weatec.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetReportRequest(
    @SerializedName("code")
    val code: String? = null,
    @SerializedName("endDate")
    val endDate: String? = null,
    @SerializedName("export")
    val export: String? = null,
    @SerializedName("startDate")
    val startDate: String? = null,
    @SerializedName("congregationId")
    val congregationId: Int? = null,
    @SerializedName("userId")
    val userId: Int? = null,
    @SerializedName("page")
    val page: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = null,
)