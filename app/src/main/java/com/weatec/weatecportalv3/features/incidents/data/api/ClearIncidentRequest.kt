package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ClearIncidentRequest(
    @SerializedName("comment_tx")
    val comment: String?,
    @SerializedName("device_id")
    val deviceId: String?,
)