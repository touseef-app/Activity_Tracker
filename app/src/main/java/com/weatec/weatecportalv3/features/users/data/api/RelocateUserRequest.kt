package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 19/06/2025
 */
data class RelocateUserRequest(
    @SerializedName("congregation")
    val congregation: Int?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("update_user_contact")
    val updateUserContact: Boolean = true,

    )