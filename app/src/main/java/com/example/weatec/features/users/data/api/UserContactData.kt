package com.example.weatec.features.users.data.api

import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.data.api.User
import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 03/06/2025
 */
data class UserContactData(
    @SerializedName("ref_contact_type_cd")
    val refContactType: String? = null,
    @SerializedName("name_tx")
    val contactTypeName: String? = null,
    @SerializedName("users")
    val usersList: List<User> = emptyList(),
    @SerializedName("contacts")
    val contactList: List<Contact> = emptyList(),
)