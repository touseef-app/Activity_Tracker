package com.weatec.weatecportalv3.features.sms_history.data

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class SmsHistoryRequest(

    @SerializedName("message") val message: String? = null,
    @SerializedName("recipient") val recipient: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("order") val order: String? = null,
    @SerializedName("sort") val sort: String? = null,

    @SerializedName("creat_dt") val createdDate: String? = null,
    @SerializedName("page") val page: Int,
    @SerializedName("per_page") val perPage: Int = AppConstants.PER_PAGE,
    )