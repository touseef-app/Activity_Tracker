package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetAppGuidelineCategoriesRequest(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("guidelines_category_type")
    val type: String? = null,
    @SerializedName("guidelines_category_level_cd")
    val level: String? = null,
    @SerializedName("guidelines_category_id")
    val id: Int? = null,
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
)