package com.example.weatec.features.apps.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName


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
    val perPage: Int = PER_PAGE,
)