package com.weatec.weatecportalv3.features.dashboard.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 16/05/2025
 */
@Serializable
data class OpenIncident(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val userName: String? = null,
    @SerializedName("incidentscount")
    val incidentsCount: Int? = null,
)