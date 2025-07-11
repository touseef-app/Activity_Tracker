package com.example.weatec.features.incidents.data.api

import com.example.weatec.features.incidents.data.Incident
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UnreviewedFlagsResponse(
    @SerializedName("data")
    val incidents: List<Incident> = emptyList(),
)