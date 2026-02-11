package com.weatec.weatecportalv3.core.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 07/05/2025
 */
@Serializable
data class CurrentUser(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("username")
    val userName: String? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("role")
    val role: String? = null,
)