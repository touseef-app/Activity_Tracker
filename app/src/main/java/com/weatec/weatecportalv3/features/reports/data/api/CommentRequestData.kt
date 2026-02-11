package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CommentRequestData(
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("wmrc_name")
    val wmrcName: String? = null,
    @SerializedName("comment_request_count")
    val commentRequestCount: Int? = null,
)