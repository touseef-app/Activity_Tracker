package com.weatec.weatecportalv3.features.my_account.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UserDevicesCountResponse(
    @SerializedName("count") val count: Int? = null,
    @SerializedName("billable_devices_count") val billableDevicesCount: Int? = null,
)