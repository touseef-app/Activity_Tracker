package com.weatec.weatecportalv3.features.devices.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceType(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("device_type_id")
    val typeId: Int? = null,

)