package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class OpenIncidentsWmrctData(
    @SerializedName("wmrc_user_id")
    val wmrcUserId: Int? = null,
    @SerializedName("wmrc_user_name")
    val wmrcUserName: String? = null,
    @SerializedName("open_incidents")
    val openIncidents: Int? = null,
)