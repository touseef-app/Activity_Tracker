package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 07/05/2025
 */
data class GetUsersRequest(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("role_id")
    val roleId: Int? = null,
    @SerializedName("page")
    val page: Int? =  null,
    @SerializedName("per_page")
    val perPage: Int? = null,
    @SerializedName("pagination")
    val pagination: String? = null,
    @SerializedName("order")
    val order: String? = "asc",
    @SerializedName("sort")
    val sort: String? = "name_tx",
)