package com.weatec.weatecportalv3.features.email_templates.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants

data class GetEmailTemplatesRequest(
    @SerializedName("page")
    val currentPage: Int = 1,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
)