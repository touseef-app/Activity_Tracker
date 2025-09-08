package com.example.weatec.features.my_account.data.api

import com.google.gson.annotations.SerializedName

data class UserDevicesCountResponse(
    @SerializedName("count") val count: Int? = null,
)