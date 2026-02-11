package com.weatec.weatecportalv3.features.incidents.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class PresetComment(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("creat_by") val createByUserId: Int? = null,
    @SerializedName("comment_tx") val comment: String? = null,
    @SerializedName("name_tx") val name: String? = null,
    @SerializedName("creat_dt") val createdAt: String? = null,
    @SerializedName("sort_order") val sortOrder: Int? = null,

    @SerializedName("_method") val method: String? = null,
)