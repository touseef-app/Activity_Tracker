package com.weatec.weatecportalv3.features.users.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 12/06/2025
 */
@Serializable
data class LoginHistoryResponse(
    @SerializedName("login_history_id")
    val loginHistoryId: String,
    @SerializedName("login_date_dt")
    val loginDate: String,
)