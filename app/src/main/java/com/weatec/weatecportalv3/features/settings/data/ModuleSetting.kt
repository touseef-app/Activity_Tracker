package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


@Serializable
data class ModuleSetting(
    val id: Int? = null,
    @SerializedName("user_id") val userId: Int? = null,
    val name: String? = null,
    val type: String? = null,
    val value: String? = null,
    val description: String? = null,
    val module: String? = null,
    @SerializedName("created_by") val createdBy: String? = null,
    @SerializedName("modified_by") val modifiedBy: String? = null,
    val active: Boolean? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)