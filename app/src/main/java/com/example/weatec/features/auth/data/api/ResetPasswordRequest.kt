package com.example.weatec.features.auth.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 02/06/2025
 */
data class ResetPasswordRequest(
    @SerializedName("token")
    val token: String,
    @SerializedName("password")
    val password: String,
)