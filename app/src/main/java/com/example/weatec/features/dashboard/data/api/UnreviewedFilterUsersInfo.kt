package com.example.weatec.features.dashboard.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 07/05/2025
 */
data class UnreviewedFilterUsersInfo(
    @SerializedName("role_id")
    val roleId: Int,
    @SerializedName("pagination")
    val pagination: String,
)