package com.weatec.weatecportalv3.features.email_templates.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class EmailHistoryStats(
    @SerializedName("sent_today") val sentToday: Int? = null,
    @SerializedName("failed_today") val failedToday: Int? = null,
    @SerializedName("sent_week") val sentWeek: Int? = null,
    @SerializedName("failed_week") val failedWeek: Int? = null,
)