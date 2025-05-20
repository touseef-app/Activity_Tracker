package com.example.weatec.features.devices.data.api

import android.util.Log.e
import com.example.weatec.features.devices.data.Device
import com.google.gson.annotations.SerializedName


data class GetUserDevicesResponse(
    @SerializedName("devices")
    val devices: List<Device> = emptyList(),
)