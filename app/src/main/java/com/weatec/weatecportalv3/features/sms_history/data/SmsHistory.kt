package com.weatec.weatecportalv3.features.sms_history.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class SmsHistory(
    @SerializedName("sms_history_id")
    val smsHistoryId: Int? = null,

    @SerializedName("recipient")
    val recipient: String? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("twilio_sid")
    val twilioSid: String? = null,

    @SerializedName("error")
    val error: String? = null,

    @SerializedName("creat_dt")
    val createdDate: String? = null,

    @SerializedName("mod_dt")
    val modifiedDate: String? = null
)