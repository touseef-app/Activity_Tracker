package com.example.weatec.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppGroup(
    @SerializedName("id")
    val id: Int? = 0,
    @SerializedName("app_group_name_tx")
    val name: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
//    @SerializedName("categorization")
//    val categorization: Map<String, String?>? = null,
)