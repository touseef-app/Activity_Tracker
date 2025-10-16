package com.weatec.weatecportalv3.features.incidents.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GuidelineCategory(
    @SerializedName("weatec_category_id")
    val categoryId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("weatec_category_type")
    val categoryType: String? = null,

)