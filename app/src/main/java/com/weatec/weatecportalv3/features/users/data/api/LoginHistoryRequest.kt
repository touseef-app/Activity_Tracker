package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 12/06/2025
 */
data class LoginHistoryRequest(
    @SerializedName("pagination")
    val pagination: String,
    @SerializedName("user_id")
    val userId: String,
)