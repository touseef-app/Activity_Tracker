package com.weatec.weatecportalv3.features.categories.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    @SerializedName("category_id")
    val categoryId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("description_tx")
    val description: String? = null,
    @SerializedName("activ_yn")
    val activeYn: String? = null,
    @SerializedName("top_level_name_tx")
    val topLevelName: String? = null,
    @SerializedName("category_type_cd")
    val categoryType: String? = null,
    @SerializedName("category_level_cd")
    val level: String? = null,
    @SerializedName("source_category_id")
    val sourceCategoryId: Int? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
    @SerializedName("_method")
    val method: String? = null,
)