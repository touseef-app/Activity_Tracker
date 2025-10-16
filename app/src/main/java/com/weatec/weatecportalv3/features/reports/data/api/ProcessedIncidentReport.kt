package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ProcessedIncidentReport(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("sent_to_local")
    val sendToLocal: Int? = null,
    @SerializedName("score_adjusted")
    val scoreAdjusted: Int? = null,
    @SerializedName("total")
    val total: Int? = null,

)