package com.weatec.weatecportalv3.features.device_high_scoring.data.api

import com.weatec.weatecportalv3.features.device_high_scoring.data.DeviceHighScoring
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetDevicesHighScoringResponse(
    @SerializedName("currentPage")
    val currentPage: String?,
    @SerializedName("totalPages")
    val totalPages: Int?,
    @SerializedName("DataRecords")
    val data: List<DeviceHighScoring>? = null,
)