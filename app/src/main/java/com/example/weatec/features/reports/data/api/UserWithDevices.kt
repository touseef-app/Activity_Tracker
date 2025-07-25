package com.example.weatec.features.reports.data.api

import com.example.weatec.features.devices.data.Device
import com.google.gson.annotations.SerializedName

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
