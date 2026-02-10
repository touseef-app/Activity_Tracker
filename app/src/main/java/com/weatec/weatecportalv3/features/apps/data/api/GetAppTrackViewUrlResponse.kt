package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetAppTrackViewUrlResponse(
    @SerializedName("track_view_url")
    val url: String? = null,
)
