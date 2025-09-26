package com.example.weatec.features.email_templates.data

import com.google.gson.annotations.SerializedName

data class EmailTemplate(
    @SerializedName("id") val id: Int?,
    @SerializedName("template_name") val templateName: String?,
    @SerializedName("template_description") val templateDescription: String?,
    @SerializedName("subject") val subject: String?,
    @SerializedName("alt_body") val altBody: String?,
    @SerializedName("body") val body: String?,
    @SerializedName("sender_name") val senderName: String?,
    @SerializedName("bcc") val bcc: String?,
    @SerializedName("cc") val cc: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?
)