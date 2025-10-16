package com.weatec.weatecportalv3.features.usage_record.data.api

import com.google.gson.annotations.SerializedName

data class GetAppEventsRequest(
    @SerializedName("app_title")
    val appTitle: String,
    @SerializedName("app_package_name")
    val appPackageName: String,
    @SerializedName("app_platform_tx")
    val appPlatform: String,
    @SerializedName("limit")
    val limit: Int,
)