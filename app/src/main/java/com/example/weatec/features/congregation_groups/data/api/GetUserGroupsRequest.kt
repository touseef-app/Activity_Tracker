package com.example.weatec.features.congregation_groups.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetUserGroupsRequest(
    @SerializedName("name_tx")
    val name: String?,
    @SerializedName("activ_yn")
    val activeYN: String? = "Y",
    @SerializedName("order")
    val order: String? = "asc",
    @SerializedName("sort")
    val sort: String? = "name_tx",
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = PER_PAGE,
)