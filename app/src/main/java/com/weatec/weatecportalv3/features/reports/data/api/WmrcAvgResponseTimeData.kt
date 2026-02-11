package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class WmrcAvgResponseTimeData(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("wmrc_name")
    val wmrcName: String? = null,
    @SerializedName("avg_response_seconds")
    val avgResponseSeconds: String? = null,
    @SerializedName("avg_response_time")
    val avgResponseTime: String? = null,
)