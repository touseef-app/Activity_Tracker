package com.example.weatec.features.incidents.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetIncidentsRequest(
    @SerializedName("startincident_dt")
    val startDate: String? = null,
    @SerializedName("endincident_dt")
    val endDate: String? = null,
    @SerializedName("incidentname_tx")
    val incidentName: String? = null,
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("count")
    var count: Boolean? = true,
    @SerializedName("user_name_tx")
    var userName: String? = null,
    @SerializedName("user_id")
    var userId: Int? = null,
    @SerializedName("limit")
    val perPage: Int = PER_PAGE,
    @SerializedName("offset")
    val offset: Int = 1,
// Todo uncomment GetIncidentsRequest params to get incidents

//    @SerializedName("group_name_tx")
//    val congregationGroupName: String? = null,
//    @SerializedName("score_nr")
//    val scoreNr: String? = null,
//    @SerializedName("app_title_tx")
//    val appName: String? = null,
//    @SerializedName("device_cd")
//    val deviceCd: Int? = null,
//    @SerializedName("type_cd")
//    val usageTypeCd: String? = null,
//    @SerializedName("device_category_type_nr")
//    val deviceCategoryTypeNr: Int? = null,
//    @SerializedName("source_tx")
//    val source: String? = null,
)
