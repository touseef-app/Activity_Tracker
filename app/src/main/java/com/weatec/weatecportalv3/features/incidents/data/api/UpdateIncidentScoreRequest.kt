package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateIncidentScoreRequest(
    @SerializedName("incident_id") val id: Int,
    @SerializedName("flag_tx") val flag: String? = null,
    @SerializedName("reason_tx") val reason: String? = null,
    @SerializedName("comment_tx") val comment: String,
    @SerializedName("score_adjust_nr") val scoreAdjustNr: Double,
    @SerializedName("status_tx2") val status: String,
)