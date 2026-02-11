package com.weatec.weatecportalv3.features.auth.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 07/05/2025
 */
@Serializable
data class SignInInfo(
    @SerializedName("username_tx")
    val usernameTx: String? = null,
    @SerializedName("hash_tx")
    val hashTx: String? = null,
)