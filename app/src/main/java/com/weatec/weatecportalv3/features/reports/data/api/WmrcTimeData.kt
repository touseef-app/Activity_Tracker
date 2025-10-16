package com.weatec.weatecportalv3.features.reports.data.api

import com.google.gson.annotations.SerializedName

data class WmrcTimeData(
    @SerializedName("td_allWmrcTime")
    val allWmrcTime: String? = null,
    @SerializedName("td_myWmrcTime")
    val myWmrcTime: String? = null
)