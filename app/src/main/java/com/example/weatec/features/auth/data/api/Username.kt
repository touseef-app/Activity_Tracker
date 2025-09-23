package com.example.weatec.features.auth.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 30/05/2025
 */
data class Username(
    @SerializedName("username_tx")
    val userName: String? = null,
)

data class Phones(
    @SerializedName("user_id,1,phone_tx")
    val phone: String? = null,
    @SerializedName("contact_id,29,cell_tx")
    val cell: String? = null,
)