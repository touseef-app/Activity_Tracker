package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class IncidentCountWmrcGroupData(
    @SerializedName("group_id")
    val groupId: Int? = null,
    @SerializedName("ref_status_cd")
    val refStatusCd: String? = null,
    @SerializedName("group_name")
    val groupName: String? = null,
    @SerializedName("wmrc_group")
    val wmrcGroup: String? = null,
    @SerializedName("wmrc_group_contact_name")
    val wmrcGroupContactName: String? = null,
    @SerializedName("yearmonth")
    val yearMonth: String? = null,
    @SerializedName("incident_count")
    val incidentCount: Int? = null
)