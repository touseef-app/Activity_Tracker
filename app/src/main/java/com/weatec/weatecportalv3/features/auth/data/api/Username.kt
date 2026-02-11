package com.weatec.weatecportalv3.features.auth.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 30/05/2025
 */
@Serializable
data class Username(
    @SerializedName("username_tx")
    val userName: String? = null,
)

@Serializable
data class PhoneDetail(
    @SerializedName("key")
    val phoneKey: String? = null,
    @SerializedName("value")
    val phoneValue: String? = null,
)