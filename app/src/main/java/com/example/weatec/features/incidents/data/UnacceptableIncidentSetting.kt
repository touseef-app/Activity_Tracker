package com.example.weatec.features.incidents.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UnacceptableIncidentSetting(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("app_list_audit")
    val name: String? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("value")
    val value: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("module")
    val module: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("active")
    val active: Boolean? = null,
)