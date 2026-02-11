package com.weatec.weatecportalv3.features.roles.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class PermissionGroup(
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("display_name")
    val displayName: String? = null,
    @SerializedName("capabilities")
    val capabilities: Map<String, String>? = null,
)