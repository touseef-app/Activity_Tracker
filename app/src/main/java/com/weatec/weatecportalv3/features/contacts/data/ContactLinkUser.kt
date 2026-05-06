package com.weatec.weatecportalv3.features.contacts.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ContactLinkUser(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("user_name_tx")
    val name: String? = null,
    @SerializedName("user_email_tx")
    val email: String? = null,
    @SerializedName("user_cell_tx")
    val cell: String? = null,
    @SerializedName("user_phone_tx")
    val phone: String? = null,
) {
}