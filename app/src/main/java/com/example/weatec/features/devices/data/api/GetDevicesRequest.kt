package com.example.weatec.features.devices.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName


data class GetDevicesRequest(
    @SerializedName("devices,activ_yn")
    val status: String? = null,
    @SerializedName("devices,platform_tx")
    val platform: String? = null,
    @SerializedName("devices,type_tx")
    var source: String? = null,
    @SerializedName("devices,category_type_nr")
    var deviceType: Int? = null,
    @SerializedName("devices,user_id")
    var assignment: String? = null,
    @SerializedName("devices,name_tx")
    var name: String? = null,
    @SerializedName("per_page")
    val perPage: Int = PER_PAGE,
    @SerializedName("page")
    val currentPage: Int = 1,
    @SerializedName("order")
    val order: String = "asc",
)
