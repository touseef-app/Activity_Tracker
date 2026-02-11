package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CreateAppCategoryRequest(
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("guidelines_category_type")
    val type: String? = null,
    @SerializedName("guidelines_category_level_cd")
    val level: String? = null,
    @SerializedName("activ_yn")
    private val activ_yn: String? = "Y",
)