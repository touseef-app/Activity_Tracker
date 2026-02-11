package com.weatec.weatecportalv3.features.usage_record.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetEventsRequest(
    @SerializedName("events,incident_id")
    val incidentId: String? = null,
    @SerializedName("events,rules_processed")
    val rules: String? = null,
    @SerializedName("events,source_cd")
    val source: String? = null,
    @SerializedName("events,title_tx")
    val pageTitle: String? = null,
    @SerializedName("events,url_tx")
    val url: String? = null,
    @SerializedName("users,user_id")
    val userId: String? = null,
    @SerializedName("devices,device_id")
    val deviceId: String? = null,
    @SerializedName("events,device_id")
    val eventDeviceId: String? = null,
    @SerializedName("events,app_title_tx")
    val appName: String? = null,
    @SerializedName("startscore_nr")
    var startScore: String? = null,
    @SerializedName("endscore_nr")
    var endScore: String? = null,
    @SerializedName("events,type_cd")
    var type: String? = null,
    @SerializedName("events,event_dt")
    var date: String? = null,
    @SerializedName("events,score_nr")
    var score: String? = null,
    @SerializedName("response_type")
    var responseType: String? = null,
    @SerializedName("per_page")
    val perPage: Int? = AppConstants.PER_PAGE,
    @SerializedName("page")
    val currentPage: Int = 1,
    val select: String? = null,
    val pagination: String? = "true"
)