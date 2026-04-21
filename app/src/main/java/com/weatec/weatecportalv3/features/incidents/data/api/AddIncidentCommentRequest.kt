package com.weatec.weatecportalv3.features.incidents.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AddIncidentCommentRequest(
    @SerializedName("contact_link_id")
    val contactLinkId: String? = null,
    @SerializedName("comment_tx")
    val comment: String? = null,
)