package com.weatec.weatecportalv3.features.scoring_dashboard.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateSyncTimeRequest(
    @SerializedName("sync_time")
    val syncTime: String? = null,
    @SerializedName("timezone")
    val timezone: String? = null,
)