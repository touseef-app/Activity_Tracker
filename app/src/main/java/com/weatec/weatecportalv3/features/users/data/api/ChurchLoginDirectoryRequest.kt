package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 02/06/2025
 */
@Serializable
data class ChurchLoginDirectoryRequest(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("order")
    val order: String? = null,
    @SerializedName("pagination")
    val pagination: String = "false",

)