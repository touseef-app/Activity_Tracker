package com.weatec.weatecportalv3.features.categories.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryType(
    @SerializedName("category_type_cd")
    val categoryTypeCd: String? = null,
)