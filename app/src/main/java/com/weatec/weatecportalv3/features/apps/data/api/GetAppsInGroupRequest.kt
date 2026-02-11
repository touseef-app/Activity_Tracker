package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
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
    val perPage: Int = AppConstants.PER_PAGE,
)