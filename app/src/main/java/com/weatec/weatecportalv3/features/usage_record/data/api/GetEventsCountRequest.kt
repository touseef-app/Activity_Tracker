package com.weatec.weatecportalv3.features.usage_record.data.api

import com.google.gson.annotations.SerializedName

data class GetEventsCountRequest(
    @SerializedName("category_type_nr")
    val categoryTypeNr: Int,
    @SerializedName("app_package_name")
    val appPackageName: String,
    @SerializedName("app_platform_tx")
    val appPlatform: String,
)