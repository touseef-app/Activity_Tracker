package com.weatec.weatecportalv3.features.scoring_dashboard.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UptimeInfo(
    @SerializedName("name")
    val name: String? = null,

    @SerializedName("state")
    val state: String? = null,

    @SerializedName("uptime")
    val uptime: String? = null,
)