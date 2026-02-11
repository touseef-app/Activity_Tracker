package com.weatec.weatecportalv3.features.reports.data.api

import com.weatec.weatecportalv3.features.devices.data.Device
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UserWithDevices(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("users_name_tx")
    val userName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("devices_array")
    val devices: List<Device>? = null,

    )
