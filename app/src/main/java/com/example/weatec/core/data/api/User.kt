package com.example.weatec.core.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 07/05/2025
 */
data class User(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("username_tx")
    val userName: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("address_tx")
    val address: String? = null,
    @SerializedName("cell_tx")
    val cell: String? = null,
    @SerializedName("phone_tx")
    val phone: String? = null,
    @SerializedName("role")
    val role: Role = Role(),
    @SerializedName("pivot")
    val pivot: Pivot = Pivot(),
    @SerializedName("contact_link_id")
    val contactLinkId: Int? = null,
)

data class Pivot(
    @SerializedName("ref_contact_type_cd")
    val refContactTypeCd: String? = null,
    @SerializedName("users_id")
    val usersId: Int? = null,
)