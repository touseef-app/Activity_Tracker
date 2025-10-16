package com.weatec.weatecportalv3.features.devices.data.api

import com.weatec.weatecportalv3.features.devices.data.Device
import com.google.gson.annotations.SerializedName


data class GetUserDevicesResponse(
    @SerializedName("devices")
    val devices: List<Device> = emptyList(),
)