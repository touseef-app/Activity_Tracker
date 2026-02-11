package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CloseMultipleIncidentsRequest(
    @SerializedName("comment_tx")
    val comment: String,
    @SerializedName("score_adjust_nr")
    val scoreAdjustNr: Int? = null,
    @SerializedName("status_tx2")
    val updatedStatus: String,
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("incidentname_tx")
    val incidentName: String? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("startincident_dt")
    val startDate: String? = null,
    @SerializedName("endincident_dt")
    val endDate: String? = null,
    @SerializedName("user_name_tx")
    var userName: String? = null,
    @SerializedName("group_name_tx")
    val congregationGroupName: String? = null,
    @SerializedName("score_nr")
    val scoreNr: String? = null,
    @SerializedName("app_title_tx")
    val appName: String? = null,
    @SerializedName("device_cd")
    val deviceCd: Int? = null,
    @SerializedName("type_cd")
    val usageTypeCd: String? = null,
    @SerializedName("device_category_type_nr")
    val deviceCategoryTypeNr: Int? = null,
    @SerializedName("source_tx")
    val source: String? = null,

)