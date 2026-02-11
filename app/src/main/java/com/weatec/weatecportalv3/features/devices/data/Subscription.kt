package com.weatec.weatecportalv3.features.devices.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Subscription(
    @SerializedName("subscription_tx")
    val subscriptionTx: String? = null,
    @SerializedName("external_user_email")
    val externalUserEmail: String? = null,
    @SerializedName("external_user_id")
    val externalUserId: String? = null,
    @SerializedName("device_id")
    val deviceId: Int? = null,
    @SerializedName("creat_dt")
    val createdDate: String? = null,
)
