package com.weatec.weatecportalv3.features.incidents.data.api

import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetIncidentsResponse(
    @SerializedName("data")
    val data: List<Incident>? = null,
    @SerializedName("total")
    val totalRecords: Int? = null,
)