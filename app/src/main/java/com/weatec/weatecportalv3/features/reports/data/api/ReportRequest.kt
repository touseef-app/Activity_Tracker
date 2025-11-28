package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class BasicReportRequest(
    @SerializedName("code")
    val code: String? = null,
    @SerializedName("endDate")
    val endDate: String? = null,
    @SerializedName("export")
    val export: String? = null,
    @SerializedName("pagination")
    val pagination: String? = null,
    @SerializedName("startDate")
    val startDate: String? = null,
    @SerializedName("userId")
    val userId: Int? = null,
    @SerializedName("mobile_view")
    val mobileView: Boolean? = null,
    @SerializedName("app_package_name")
    val appPackageName: String? = null,
    @SerializedName("app_group_id")
    val appGroupId: Int? = null,
    @SerializedName("device_type")
    val deviceType: Int? = null,
    @SerializedName("app_group_name")
    val appGroupName: String? = null,
    @SerializedName("month")
    val month: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("page")
    val page: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = null,
)


@Serializable
data class DetailedReportRequest(
    @SerializedName("code")
    val code: String? = null,
    @SerializedName("endDate")
    val endDate: String? = null,
    @SerializedName("export")
    val export: String? = null,
    @SerializedName("pagination")
    val pagination: String? = null,
    @SerializedName("startDate")
    val startDate: String? = null,
    @SerializedName("congregationId")
    val congregationId: Int? = null,
    @SerializedName("userId")
    val userId: Int? = null,
    @SerializedName("userType")
    val userType: String? = null,
    @SerializedName("includeInactiveDevices")
    val includeInactiveDevices: Boolean? = null,
    @SerializedName("month")
    val month: Int? = null,
    @SerializedName("year")
    val year: Int? = null,
    @SerializedName("page")
    val page: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = null,
)