package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 03/06/2025
 */
@Serializable
data class GetUserRulesRequest(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int,
)