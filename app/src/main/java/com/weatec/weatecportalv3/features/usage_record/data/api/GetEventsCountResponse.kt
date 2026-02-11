package com.weatec.weatecportalv3.features.usage_record.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class GetEventsCountResponse(
    @SerializedName("count")
    val count: Int,
)