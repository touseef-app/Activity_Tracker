package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 19/06/2025
 */
@Serializable
data class RelocateUserRequest(
    @SerializedName("congregation")
    val congregation: Int?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("update_user_contact")
    val updateUserContact: Boolean = true,

    )