package com.example.weatec.features.apps.data

import com.google.gson.annotations.SerializedName

data class AppCategoryLevel(
    @SerializedName("points_nr")
    val pointNr: Int? = 0,
    @SerializedName("category_level_cd")
    val categoryLevelCD: String? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
)