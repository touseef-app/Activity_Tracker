package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants

data class GetAppTrackViewUrlResponse(
    @SerializedName("track_view_url")
    val url: String? = null,
)