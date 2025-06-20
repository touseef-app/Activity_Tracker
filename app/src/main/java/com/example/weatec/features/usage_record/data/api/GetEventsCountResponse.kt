package com.example.weatec.features.usage_record.data.api

import com.google.gson.annotations.SerializedName

data class GetEventsCountResponse(
    @SerializedName("count")
    val count: Int,
)