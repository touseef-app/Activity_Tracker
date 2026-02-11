package com.weatec.weatecportalv3.features.categories.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetCategoriesRequest(
    @SerializedName("per_page")
    val perPage: Int? = AppConstants.PER_PAGE,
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