package com.weatec.weatecportalv3.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppGuidelineCategory(
    @SerializedName("guidelines_category_id")
    val id: Int? = 0,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("guidelines_category_type")
    val categoryType: String? = null,
    @SerializedName("guidelines_category_level_cd")
    val categoryLevelCD: String? = null,
    @SerializedName("guidelines_category_original_score_nr")
    val categoryScoreNr: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
    @SerializedName("_method")
    val method: String = "PUT",
)