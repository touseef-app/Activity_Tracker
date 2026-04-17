package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class RuleAndScoreAdjustmentRequest(
    @SerializedName("incident_id") val incidentId: Int,
    @SerializedName("device_id") val deviceId: String? = null,
    @SerializedName("adjust_score_nr") val adjustScoreNr: String? = null,
    @SerializedName("comment_tx") val comment: String? = null,
    @SerializedName("reason_tx") val reason: String? = null,

    @SerializedName("status_tx2") val status: String? = null,
    @SerializedName("guidelines_category") val guidelinesCategory: String? = null,
    @SerializedName("flag_tx") val flag: String? = null,
)