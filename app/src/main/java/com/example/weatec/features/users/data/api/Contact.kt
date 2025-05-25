package com.example.weatec.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 26/05/2025
 */
data class Contact(
    @SerializedName("contact_id")
    val contactId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("company_tx")
    val company: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("email2_tx")
    val alternateEmail: String? = null,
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
    val zip: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
)