package com.example.weatec.features.categories.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetCategoriesRequest(
    @SerializedName("per_page")
    val perPage: Int? = PER_PAGE,
    @SerializedName("page")
    val page: Int? = 1,
    @SerializedName("source_category_id")
    val sourceCategoryId: String? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("category_type_cd")
    val categoryType: String? = null,
    @SerializedName("category_level_cd")
    val level: String? = null,
    @SerializedName("top_level_name_tx")
    val topLevelName: String? = null,
)