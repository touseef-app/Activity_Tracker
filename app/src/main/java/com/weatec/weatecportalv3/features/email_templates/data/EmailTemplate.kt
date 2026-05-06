package com.weatec.weatecportalv3.features.email_templates.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class EmailTemplate(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("template_name") val templateName: String? = null,
    @SerializedName("template_description") val templateDescription: String? = null,
    @SerializedName("subject") val subject: String? = null,
    @SerializedName("alt_body") val altBody: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("sender_name") val senderName: String? = null,
    @SerializedName("sender_email") val senderEmail: String? = null,
    @SerializedName("bcc") val bcc: String? = null,
    @SerializedName("cc") val cc: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,

    @SerializedName("_method")
    private val _method: String? = null
)