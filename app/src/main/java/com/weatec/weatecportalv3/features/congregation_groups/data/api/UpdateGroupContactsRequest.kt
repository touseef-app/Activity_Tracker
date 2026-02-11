package com.weatec.weatecportalv3.features.congregation_groups.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateGroupContactsRequest(
    val groupId: Int,
    @SerializedName("contacts")
    val contacts: List<UpdateGroupContact>,
    @SerializedName("update_user_contact")
    val updateUserContact: Boolean = true,
)

@Serializable
data class UpdateGroupContact(
    @SerializedName("contact_id")
    val contactId: Int?,
    @SerializedName("type")
    val type: String?,
)