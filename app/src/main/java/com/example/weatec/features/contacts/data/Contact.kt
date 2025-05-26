package com.example.weatec.features.contacts.data

import com.google.gson.annotations.SerializedName

class Contact(
    @SerializedName("contact_id")
    val contactId: Int = 0,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("username_tx")
    val userName: String? = null,
    @SerializedName("company_tx")
    val companyName: String? = null,
    @SerializedName("email_tx")
    val email: String? = null,
    @SerializedName("email2_tx")
    val alternateEmail: String? = null,
    @SerializedName("address_tx")
    val address: String? = null,
    @SerializedName("cell_tx")
    val cell: String? = null,
    @SerializedName("phone_tx")
    val phone: String? = null,
    @SerializedName("city_tx")
    val city: String? = null,
    @SerializedName("state_tx")
    val state: String? = null,
    @SerializedName("zip_tx")
    val zipCode: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
    ) {

    val fullAddress: String
        get() = listOf<String?>(
            address,
            city,
            listOf<String?>(state, zipCode).filter { it != null }.joinToString(", ")
        ).filter { it != null }.joinToString("\n")

}