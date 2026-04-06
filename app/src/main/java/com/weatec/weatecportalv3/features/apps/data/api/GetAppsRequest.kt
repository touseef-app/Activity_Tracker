package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetAppsRequest(
    @SerializedName("app_platform_tx")
    val appPlatform: String? = null,
    @SerializedName("app_hash")
    val appHash: String? = null,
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
    val page: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = AppConstants.PER_PAGE,
    @SerializedName("app_group_id")
    val appGroupId: Int? = null,
    @SerializedName("name_tx")
    val userName: String? = null,
    @SerializedName("app_list_specific_users")
    val appListSpecificUsers: Boolean? = null,
    @SerializedName("user_id")
    val userId: String? = null,
)