package com.example.weatec.features.incidents.data.api

import com.google.gson.annotations.SerializedName


data class CloseMultipleIncidentsRequest(
    @SerializedName("comment_tx")
    val comment: String? = null,
    @SerializedName("incident_id")
    val incidentId: Int? = null,
    @SerializedName("score_adjust_nr")
    val scoreAdjustNr: Int? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("status_tx2")
    val updatedStatus: String? = null,
)