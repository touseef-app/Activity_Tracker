package com.weatec.weatecportalv3.features.contacts.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetContactsRequest(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("phone_tx")
    val phone: String? = null,
    @SerializedName("cell_tx")
    val cell: String? = null,
    @SerializedName("address_tx")
    val address: String? = null,
    @SerializedName("city_tx")
    val city: String? = null,
    @SerializedName("state_tx")
    val state: String? = null,
    @SerializedName("zip_tx")
    val zipCode: String? = null,
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
    @SerializedName("order")
    val order: String? = "desc",
    @SerializedName("activ_yn")
    val status: String? = "Y",
)