package com.weatec.weatecportalv3.features.reports.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ReviewedIncident(
    @SerializedName("log_id")
    val logId: Int? = null,
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    @SerializedName("incidentname_tx")
    val name: String? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("old_ref_status_cd")
    val oldRefStatus: String? = null,
    @SerializedName("new_ref_status_cd")
    val newRefStatus: String? = null,
    @SerializedName("user_who_created_incident_id")
    val createdById: Int? = null,
    @SerializedName("user_who_created_incident_name_tx")
    val createdByName: String? = null,
    @SerializedName("user_who_changed_status_id")
    val reviewedById: Int? = null,
    @SerializedName("user_who_changed_status_name_tx")
    val reviewedByName: String? = null,
    @SerializedName("group_name_tx")
    val groupName: String? = null,

)