package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UnacceptableIncidentSetting(
    @SerializedName("id") val id: Int? = null,

    @SerializedName("user_id") val userId: Int? = null,

    @SerializedName("name") val name: String? = null,

    @SerializedName("type") val type: String? = null,

    @SerializedName("value") val value: String? = null,

    @SerializedName("description") val description: String? = null,

    @SerializedName("module") val module: String? = null,

    @SerializedName("created_by") val createdBy: String? = null,

    @SerializedName("modified_by") val modifiedBy: String? = null,

    @SerializedName("active") val active: Boolean? = null,

    @SerializedName("created_at") val createdAt: String? = null,

    @SerializedName("updated_at") val updatedAt: String? = null,

    @SerializedName("_method") private val _method: String? = "PUT",
)