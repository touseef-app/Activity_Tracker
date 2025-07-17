package com.example.weatec.features.settings.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetSettingsRequest(
    @SerializedName("module")
    val module: String? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("description")
    val description: String? = null,

    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = PER_PAGE,

)