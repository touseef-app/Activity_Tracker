package com.weatec.weatecportalv3.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppCategorization(

    @SerializedName("1")
    val otherDevice: AppDeviceCategory? = null,
    @SerializedName("2")
    val phone: AppDeviceCategory? = null,
    @SerializedName("3")
    val otherMdmDevice: AppDeviceCategory? = null,
    @SerializedName("4")
    val otherPhoneMdmDevice: AppDeviceCategory? = null,

    @SerializedName("sameScoring")
    val sameScoring: Boolean? = null,
    @SerializedName("sameScoringmdm")
    val sameScoringMDM: Boolean? = null,
    @SerializedName("sameScoringOthermdm")
    val sameScoringOtherMDM: Boolean? = null,
)