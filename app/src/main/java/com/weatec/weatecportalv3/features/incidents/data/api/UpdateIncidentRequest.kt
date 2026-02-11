package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateIncidentRequest(
    @SerializedName("incident_id") val id: Int,
    @SerializedName("contacts") val contacts: List<Int?>? = null,
    @SerializedName("attachment") val attachment: Boolean? = null,
    @SerializedName("ref_status_cd") val refStatusCd: String? = null,
    @SerializedName("comment") val comment: String? = null,
    @SerializedName("action_type_tx") val actionType: String? = null,
    @SerializedName("_method") private val method: String? = "PUT",
)