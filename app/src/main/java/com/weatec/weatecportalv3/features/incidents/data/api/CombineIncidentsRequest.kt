package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CombineIncidentsRequest(
    @SerializedName("incident_id")
    val incidentId: Int,
    @SerializedName("incident_ids")
    val incidentIds: List<Int>,
    @SerializedName("_method") val method: String = "PUT",
)