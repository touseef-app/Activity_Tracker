package com.example.weatec.features.usage_record.data.api

import com.google.gson.annotations.SerializedName


data class GetRecordsRequest(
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
    @SerializedName("per_page")
    val perPage: Int = 100,
    @SerializedName("page")
    val currentPage: Int = 1,
    val select: String = "device_internal_id,event_id,url_tx,title_tx,app_title_tx,extra,type_cd,score_nr,users.name_tx as user_name_tx,events.creat_dt"
)