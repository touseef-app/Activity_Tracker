package com.example.weatec.features.email_templates.data.api

import com.example.weatec.core.utils.AppConstants.PER_PAGE
import com.google.gson.annotations.SerializedName

data class GetEmailTemplatesRequest(
    @SerializedName("page")
    val currentPage: Int = 1,
    @SerializedName("per_page")
    val perPage: Int = PER_PAGE,
)