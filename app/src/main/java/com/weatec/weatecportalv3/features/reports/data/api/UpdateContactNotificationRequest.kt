package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateContactNotificationRequest(
    @SerializedName("contact_ids")
    val contactIds: List<Int>,
    @SerializedName("sms_alert_yn")
    val smsAlertYn: String,
)