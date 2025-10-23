package com.weatec.weatecportalv3.features.scoring_dashboard.data

import com.google.gson.annotations.SerializedName

data class DateWiseStats(
    @SerializedName("datewise_stats")
    val stats: Map<String,TimeStats>? = null
)