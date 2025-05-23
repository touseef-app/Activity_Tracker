package com.example.weatec.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 21/05/2025
 */
data class GroupFilterRequest(
    @SerializedName("activ_yn")
    val activeYN: String,
    @SerializedName("pagination")
    val pagination: String = "false",
    @SerializedName("ref_group_type_cd")
    val refGroupTypeCd: String = "CONGREGATION",
)