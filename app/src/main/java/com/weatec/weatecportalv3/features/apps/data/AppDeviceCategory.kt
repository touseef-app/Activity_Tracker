package com.weatec.weatecportalv3.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppDeviceCategory(
    @SerializedName("device_type_nr")
    val deviceTypeNr: Int? = null,
    @SerializedName("app_type_nr")
    val appTypeNr: Int? = null,
    @SerializedName("old_app_type_nr")
    val oldAppTypeNr: Int? = null,
    @SerializedName("app_type_tx")
    val appTypeName: String? = null,
    @SerializedName("category_name_tx")
    val categoryName: String? = null,
    @SerializedName("old_category_id")
    val oldCategoryId: String? = null,
    @SerializedName("category_id")
    val categoryId: Int? = null,
    @SerializedName("category_level_cd")
    val categoryLevel: String? = null,
    @SerializedName("manual_score_nr")
    val manualScoreNr: String? = null,
)