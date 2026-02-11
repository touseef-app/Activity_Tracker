package com.weatec.weatecportalv3.features.my_account.data.api

import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetMyContactsResponse(
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("contacts") val contacts: List<Contact>? = null,
)