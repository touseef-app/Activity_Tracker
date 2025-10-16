package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


@Serializable
data class ScoreAdjustmentFlag(
    @SerializedName("flag_id")
    val flagId: Int? = null,
    @SerializedName("flag_tx")
    val flagName: String? = null,
    @SerializedName("flag_score_nr")
    val flagScoreNr: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)