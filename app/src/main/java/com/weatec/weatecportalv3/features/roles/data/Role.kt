package com.weatec.weatecportalv3.features.roles.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 20/05/2025
 */
@Serializable
data class Role(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("users_count")
    val usersCount: Int? = null
)