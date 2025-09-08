package com.example.weatec.features.my_account.data.api

import com.google.gson.annotations.SerializedName

data class UpdateUserDevicesCountRequest(
    @SerializedName("manual_device_count") val count: Int? = null,
)