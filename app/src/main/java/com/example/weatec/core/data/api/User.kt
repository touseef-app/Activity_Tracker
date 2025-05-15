package com.example.weatec.core.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 07/05/2025
 */
data class User(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("username_tx")
    val userName: String? = null,
)