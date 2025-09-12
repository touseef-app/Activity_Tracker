package com.example.weatec.core.data.api

import com.google.gson.annotations.SerializedName

data class PaginationResponse<T>(
    @SerializedName("current_page")
    val currentPage: Int = 1,
    @SerializedName("last_page")
    val totalPages: Int = 1,
    @SerializedName("total")
    val totalRecords: Int? = null,
    @SerializedName("data")
    val data: T? = null,
)