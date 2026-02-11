package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 04/06/2025
 */
@Serializable
data class UpdateContactRequest(
    @SerializedName("activ_yn")
    val activeYN: String,
    @SerializedName("contact_id")
    val contactId: Int,
    @SerializedName("ref_contact_type_cd")
    val refContactTypeCd: String,
    @SerializedName("users_id")
    val userId: String,
)