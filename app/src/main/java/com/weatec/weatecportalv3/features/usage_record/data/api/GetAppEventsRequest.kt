package com.weatec.weatecportalv3.features.usage_record.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetAppEventsRequest(
    @SerializedName("limit")
    val limit: Int,
    @SerializedName("app_id")
    val appId: Int,
)