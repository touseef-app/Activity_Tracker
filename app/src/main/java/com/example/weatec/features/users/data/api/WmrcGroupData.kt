package com.example.weatec.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 21/05/2025
 */
data class WmrcGroupData(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("group_id")
    val groupId: Int? = null
)