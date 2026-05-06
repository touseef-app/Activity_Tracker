package com.weatec.weatecportalv3.features.devices.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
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
    @SerializedName("dea,subscription_tx")
    var subscriptionName: String? = null,
    @SerializedName("dea,external_user_email")
    var subscriptionEmail: String? = null,
    @SerializedName("devices,device_tx")
    var deviceId: String? = null,
    @SerializedName("global_search")
    var globalSearch: String? = null,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
    @SerializedName("page")
    val currentPage: Int = 1,
    @SerializedName("order")
    val order: String = "asc",
)
