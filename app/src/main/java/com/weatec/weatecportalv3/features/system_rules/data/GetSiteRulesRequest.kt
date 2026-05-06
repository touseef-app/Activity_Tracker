package com.weatec.weatecportalv3.features.system_rules.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetSiteRulesRequest(
    @SerializedName("title_tx")
    val pageTitle: String,
    @SerializedName("url_tx")
    val url: String,
)