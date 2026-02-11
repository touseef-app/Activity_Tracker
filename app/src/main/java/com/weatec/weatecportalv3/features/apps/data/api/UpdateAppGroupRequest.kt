package com.weatec.weatecportalv3.features.apps.data.api

import com.weatec.weatecportalv3.features.apps.data.AppCategorization
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateAppGroupRequest(
    @SerializedName("activ_yn")
    val activeYN: String,
    @SerializedName("app_group_name_tx")
    val appGroupName: String,
    @SerializedName("app_ids")
    val appIds: List<Int> = emptyList(),
    @SerializedName("categorization")
    val categorization: AppCategorization,
    @SerializedName("_method")
    val method: String = "put"
)