package com.weatec.weatecportalv3.features.auth.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 02/06/2025
 */
data class VerifyOtpRequest(
    @SerializedName("username_tx")
    val userName: String,
    @SerializedName("OTP")
    val Otp: String,
)