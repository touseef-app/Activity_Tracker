package com.weatec.weatecportalv3.features.auth.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 29/05/2025
 */
@Serializable
data class ForgotPasswordRequest(
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("phone_tx")
    val phone: String,
    @SerializedName("resend_token")
    val resendToken: Boolean? = null,
    @SerializedName("username_tx")
    val userName: String,
)