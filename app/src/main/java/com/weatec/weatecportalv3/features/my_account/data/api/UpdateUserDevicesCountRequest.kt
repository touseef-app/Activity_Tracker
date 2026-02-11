package com.weatec.weatecportalv3.features.my_account.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserDevicesCountRequest(
    @SerializedName("manual_device_count") val count: Int? = null,
)