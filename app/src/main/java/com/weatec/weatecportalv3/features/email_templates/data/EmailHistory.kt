package com.weatec.weatecportalv3.features.email_templates.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class EmailHistory(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("recipient") val recipient: String? = null,
    @SerializedName("subject") val subject: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("attachment_path") val attachmentPath: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("error_message") val errorMessage: String? = null,
    @SerializedName("batch") val batch: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
)