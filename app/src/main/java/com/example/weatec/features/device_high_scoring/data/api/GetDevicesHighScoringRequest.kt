package com.example.weatec.features.device_high_scoring.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetDevicesHighScoringRequest(
    @SerializedName("page")
    val currentPage: Int = 1,
    @SerializedName("per_page")
    val perPage: Int = PER_PAGE,
    @SerializedName("start_dt")
    val startDate: String? = null,
)