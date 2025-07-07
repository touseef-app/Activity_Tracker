package com.example.weatec.features.my_account.data.api

import com.example.weatec.features.contacts.data.Contact
import com.google.gson.annotations.SerializedName

data class GetMyContactsResponse(
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("contacts") val contacts: List<Contact>? = null,
)