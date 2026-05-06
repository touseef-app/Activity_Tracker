package com.weatec.weatecportalv3.features.usage_record.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class EventCategory(
    @SerializedName("event_id")
    val eventId: Int? = null,
    @SerializedName("category_id")
    val categoryId: Int? = null,
    @SerializedName("ref_category_name_tx")
    val name: String? = null,
    @SerializedName("category_level_cd")
    val level: String? = null,
    @SerializedName("category_original_score_nr")
    val originalWeight: String? = null,
    @SerializedName("category_level_points_nr")
    val categoryWeight: Int? = null,
    @SerializedName("category_type_cd")
    val categoryType: String? = null,
    @SerializedName("top_level_name_tx")
    val topLevelName: String? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
)
