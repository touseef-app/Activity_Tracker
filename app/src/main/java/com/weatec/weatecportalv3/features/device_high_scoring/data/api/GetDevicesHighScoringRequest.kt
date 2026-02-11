package com.weatec.weatecportalv3.features.device_high_scoring.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetDevicesHighScoringRequest(
    @SerializedName("page")
    val currentPage: Int = 1,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
    @SerializedName("start_dt")
    val startDate: String? = null,
)