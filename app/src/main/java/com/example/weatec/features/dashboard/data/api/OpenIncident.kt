package com.example.weatec.features.dashboard.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 16/05/2025
 */
data class OpenIncident(
    @SerializedName("user_id")
    val userId: String? = null,
    @SerializedName("name_tx")
    val userName: String? = null,
    @SerializedName("incidentscount")
    val incidentsCount: Int? = null,
)