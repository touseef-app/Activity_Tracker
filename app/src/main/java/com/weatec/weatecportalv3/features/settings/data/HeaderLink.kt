package com.weatec.weatecportalv3.features.settings.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class HeaderLink(

    @SerializedName("link_id") val linkId: Int? = null,
    @SerializedName("link_tx") val linkTx: String? = null,
    @SerializedName("activ_yn") val activeYN: String? = null,
    @SerializedName("enable_yn") val enableYN: String? = null,
    @SerializedName("link_url") val linkUrl: String? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)