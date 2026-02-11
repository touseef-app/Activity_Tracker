package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class EmailNewPasswordRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("email_to")
    val emailTo: String?,
    @SerializedName("force_change_pass")
    val forceChangePass: Int?,
    @SerializedName("name_tx")
    val name: String?,
    @SerializedName("password")
    val password: String?,
    @SerializedName("username_tx")
    val username: String?,

    )