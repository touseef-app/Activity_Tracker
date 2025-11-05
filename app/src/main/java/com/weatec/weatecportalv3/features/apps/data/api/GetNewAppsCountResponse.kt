package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName

data class GetNewAppsCountResponse(
    @SerializedName("count")
    val count: Int,
)