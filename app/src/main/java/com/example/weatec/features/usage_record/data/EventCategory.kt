package com.example.weatec.features.usage_record.data

import com.google.gson.annotations.SerializedName

data class EventCategory(
    @SerializedName("ref_category_name_tx")
    val name: String? = null,
    @SerializedName("category_level_cd")
    val level: String? = null,
    @SerializedName("category_original_score_nr")
    val originalWeight: String? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
)