package com.weatec.weatecportalv3.features.incidents.data.api

import com.weatec.weatecportalv3.features.incidents.data.PresetComment
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdatePresetCommentsOrderRequest(
    @SerializedName("comments") val comments: List<PresetComment>,
    @SerializedName("_method") private val method: String? = "PUT",
)