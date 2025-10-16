package com.weatec.weatecportalv3.features.incidents.data.api

import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.google.gson.annotations.SerializedName

data class GetIncidentsResponse(
    @SerializedName("data")
    val data: List<Incident>? = null,
    @SerializedName("Total")
    val totalRecords: Int? = null,
)