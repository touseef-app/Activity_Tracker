package com.weatec.weatecportalv3.features.users.data.api

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.data.api.User
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 03/06/2025
 */
@Serializable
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