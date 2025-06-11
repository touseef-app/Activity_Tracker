package com.example.weatec.features.apps.data.api

import com.google.gson.annotations.SerializedName

data class GetAppsRequest(
    @SerializedName("order")
    val order: String? = "desc",
    @SerializedName("page")
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int = 100,
)