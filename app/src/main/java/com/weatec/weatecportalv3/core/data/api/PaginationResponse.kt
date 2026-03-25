package com.weatec.weatecportalv3.core.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class PaginationResponse<T>(
    @SerializedName("current_page")
    val currentPage: Int = 1,
    @SerializedName("last_page")
    val totalPages: Int = 1,
    @SerializedName("total")
    val totalRecords: Int? = null,
    @SerializedName("next_page_url")
    val nextPageUrl: String? = null,
    @SerializedName("data")
    val data: T? = null,
)