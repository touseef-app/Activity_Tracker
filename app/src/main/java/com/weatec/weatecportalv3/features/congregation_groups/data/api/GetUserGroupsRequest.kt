package com.weatec.weatecportalv3.features.congregation_groups.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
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
    val perPage: Int = AppConstants.PER_PAGE,
)