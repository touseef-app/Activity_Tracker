package com.weatec.weatecportalv3.features.auth.data.api

import com.weatec.weatecportalv3.core.data.api.CurrentUser
import com.weatec.weatecportalv3.features.auth.data.Permission
import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 07/05/2025
 */
data class SignInResponse(
    @SerializedName("accessToken")
    val accessToken: String? = null,
    @SerializedName("token_type")
    val tokenType: String? = null,
    @SerializedName("user")
    val currentUser: CurrentUser? = null,
    @SerializedName("permissions")
    val permissions: List<Permission>? = null,
)