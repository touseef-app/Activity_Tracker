package com.example.weatec.features.congregation_groups.data

import com.example.weatec.features.contacts.data.Contact
import com.google.gson.annotations.SerializedName

data class GroupContact(
    @SerializedName("group_contact_id")
    val groupContactId: Int? = null,
    @SerializedName("group_id")
    val groupId: Int? = null,
    @SerializedName("contact_id")
    val contactId: Int? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("contacts")
    val contact: Contact? = null,
)