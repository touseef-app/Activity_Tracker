package com.weatec.weatecportalv3.features.users.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 03/06/2025
 */
@Serializable
data class ChurchDirectoryLogin(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("device_identifier")
    val deviceName: String? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("creat_dt")
    val firstUseDate: String? = null,
    @SerializedName("mod_dt")
    val lastAuthDate: String? = null,
    @SerializedName("expiry_dt")
    val tokenExpiryDate: String? = null,
    )
