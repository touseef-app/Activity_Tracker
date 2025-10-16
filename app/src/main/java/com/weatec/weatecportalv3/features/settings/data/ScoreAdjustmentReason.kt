package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ScoreAdjustmentReason(
    @SerializedName("reason_id")
    val reasonId: Int? = null,
    @SerializedName("reason_tx")
    val reasonName: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)