package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName

data class GetAppTrackViewUrlRequest(
    @SerializedName("app_package_name")
    val appPackageName: String? = null,
    @SerializedName("app_platform_tx")
    val appPlatform: String? = null,
)