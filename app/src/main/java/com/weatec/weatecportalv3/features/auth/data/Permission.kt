package com.weatec.weatecportalv3.features.auth.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 07/05/2025
 */
@Serializable
data class Permission(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("role_id")
    val roleId: Int? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("capability")
    val capability: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
)