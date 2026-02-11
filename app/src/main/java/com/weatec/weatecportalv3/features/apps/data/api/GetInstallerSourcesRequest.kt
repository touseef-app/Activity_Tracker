package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetInstallerSourcesRequest(
//    @SerializedName("app_group_name_tx")
//    val groupName: String? = null,
//    @SerializedName("id")
//    val groupID: String? = null,
    @SerializedName("order")
    val order: String? = "asc",
    @SerializedName("page")
    val page: Int,
    @SerializedName("select")
    val select: String? = null,
    @SerializedName("global_search")
    val globalSearch: String? = null,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
)