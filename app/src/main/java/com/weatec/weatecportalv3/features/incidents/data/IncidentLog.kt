package com.weatec.weatecportalv3.features.incidents.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class IncidentLog(
    @SerializedName("log_id")
    val logId: Int? = null,
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
    @SerializedName("user")
    val user: LogUser? = null,
)

@Serializable
data class LogUser(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
)