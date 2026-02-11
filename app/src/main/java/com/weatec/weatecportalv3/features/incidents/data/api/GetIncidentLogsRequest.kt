package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetIncidentLogsRequest(
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    val perPage: Int = AppConstants.PER_PAGE,
    @SerializedName("offset")
    val offset: Int = 1,
    @SerializedName("order")
    val order: String? = "desc",
    @SerializedName("sort")
    val sort: String? = "creat_dt",
    @SerializedName("pagination")
    val pagination: String? = null,
)