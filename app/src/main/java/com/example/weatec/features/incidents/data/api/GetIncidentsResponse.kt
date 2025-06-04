package com.example.weatec.features.incidents.data.api

import com.example.weatec.features.incidents.data.Incident
import com.google.gson.annotations.SerializedName

data class GetIncidentsResponse(
    @SerializedName("data")
    val data: List<Incident>? = null,
    @SerializedName("Total")
    val totalRecords: Int? = null,
)