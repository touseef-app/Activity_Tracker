package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ProcessedLocalIncidentReport(
    @SerializedName("items")
    val items: List<ProcessedLocalIncidentItem> = emptyList(),
    @SerializedName("newIncidentsSum")
    val newIncidentsSum: Int? = null,
)

@Serializable
data class ProcessedLocalIncidentItem(
    @SerializedName("group_id")
    val groupId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("ref_group_type_cd")
    val refGroupTypeCd: String? = null,
    @SerializedName("incident_closed")
    val incidentClosed: Int? = null,
    @SerializedName("new_incidents")
    val newIncidents: Int? = null,
    @SerializedName("total_incidents")
    val totalIncidents: Int? = null,
    @SerializedName("remaining_incidents")
    val remainingIncidents: Int? = null,
)