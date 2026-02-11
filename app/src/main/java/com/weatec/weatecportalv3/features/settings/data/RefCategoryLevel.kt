package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class RefCategoryLevel(
    @SerializedName("points_nr")
    val pointNr: Int? = 0,
    @SerializedName("category_level_cd")
    val categoryLevelCD: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)