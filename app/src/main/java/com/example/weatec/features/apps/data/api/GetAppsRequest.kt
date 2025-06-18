package com.example.weatec.features.apps.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetAppsRequest(
    @SerializedName("app_platform_tx")
    val appPlatform: String? = null,
    @SerializedName("app_name_tx")
    val appName: String? = null,
    @SerializedName("app_package_name")
    val appPackageName: String? = null,
    @SerializedName("categorization")
    val categorization: String? = null,
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("order")
    val order: String? = "desc",
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = PER_PAGE,
)