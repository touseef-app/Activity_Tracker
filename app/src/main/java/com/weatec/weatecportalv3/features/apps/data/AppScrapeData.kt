package com.weatec.weatecportalv3.features.apps.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AppScrapeData(
    val title: String? = null,
    val description: String? = null,
)