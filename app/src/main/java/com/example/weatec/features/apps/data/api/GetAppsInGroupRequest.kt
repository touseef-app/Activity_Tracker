package com.example.weatec.features.apps.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetAppsInGroupRequest(
    @SerializedName("app_group_id")
    val appGroupId: String,
    @SerializedName("app_hash")
    val appName: String? = null,
    @SerializedName("order")
    val order: String? = "desc",
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = PER_PAGE,
)