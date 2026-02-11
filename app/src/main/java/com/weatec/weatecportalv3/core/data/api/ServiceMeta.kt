package com.weatec.weatecportalv3.core.data.api

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class ServiceMeta(
    @SerializedName("requested_at")
    val requested_at: String? = null,
    @SerializedName("current_page")
    val currentPage: Int? = null,
    @SerializedName("from")
    val from: Int? = null,
    @SerializedName("to")
    val to: Int? = null,
    @SerializedName("last_page")
    val lastPage: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = null,
    @SerializedName("total")
    val total: Int? = null,
)
