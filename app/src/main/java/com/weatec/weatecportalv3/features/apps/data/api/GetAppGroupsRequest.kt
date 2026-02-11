package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetAppGroupsRequest(
    @SerializedName("app_group_name_tx")
    val groupName: String? = null,
    @SerializedName("id")
    val groupID: String? = null,
    @SerializedName("order")
    val order: String? = "asc",
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
)