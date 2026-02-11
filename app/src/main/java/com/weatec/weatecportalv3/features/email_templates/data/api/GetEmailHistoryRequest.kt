package com.weatec.weatecportalv3.features.email_templates.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetEmailHistoryRequest(
    @SerializedName("batch")
    val batch: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("order")
    val order: String? = null,
    @SerializedName("recipient")
    val recipient: String? = null,
    @SerializedName("sort")
    val sort: String? = "created_at",
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("subject")
    val subject: String? = null,
    @SerializedName("page")
    val currentPage: Int = 1,
    @SerializedName("per_page")
    val perPage: Int = AppConstants.PER_PAGE,
)