package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 12/06/2025
 */
@Serializable
data class TempDivisionAccessResponse(
    @SerializedName("temp_access_id")
    val tempAccessId: Int?,
    @SerializedName("user_id")
    val userId: Int?,
    @SerializedName("group_id")
    val groupId: Int?,
)