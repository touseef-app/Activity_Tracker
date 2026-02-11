package com.weatec.weatecportalv3.features.settings.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetSettingsRequest(
    @SerializedName("module")
    val module: String? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("value")
    val value: String? = null,

    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,

    )