package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ContactType(

    @SerializedName("ref_contact_type_cd") val refContactTypeCd: String? = null,
    @SerializedName("name_tx") val name: String? = null,
    @SerializedName("activ_yn") val activeYN: String? = null,
    @SerializedName("sort_order") val sortOrder: Int? = null,
    @SerializedName("user_limit") val userLimit: Int? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)