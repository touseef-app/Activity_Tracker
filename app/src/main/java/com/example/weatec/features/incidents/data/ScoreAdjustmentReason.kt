package com.example.weatec.features.incidents.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ScoreAdjustmentReason(
    @SerializedName("reason_id")
    val reasonId: Int? = null,
    @SerializedName("reason_tx")
    val reasonName: String? = null,
)