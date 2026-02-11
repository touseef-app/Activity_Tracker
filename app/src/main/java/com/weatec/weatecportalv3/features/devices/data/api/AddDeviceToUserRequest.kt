package com.weatec.weatecportalv3.features.devices.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AddDeviceToUserRequest(
    @SerializedName("category_type_nr")
    val categoryTypeNr: String,
    @SerializedName("device_id")
    val deviceId: Int,
)
