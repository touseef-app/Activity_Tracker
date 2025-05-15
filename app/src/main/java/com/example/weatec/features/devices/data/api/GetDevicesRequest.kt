package com.example.weatec.features.devices.data.api

import android.R.attr.type
import android.companion.DeviceFilter
import com.google.gson.annotations.SerializedName


data class GetDevicesRequest(
    val perPage: Int = 100,
    var status: String? = null,
    var platform: String? = null
)

fun GetDevicesRequest.toQueryMap(): Map<String, String> {
    val map = mutableMapOf<String, String>()
    perPage.let { map["per_page"] = it.toString() }
    status?.let { map["activ_yn"] = it }
    platform?.let { map["platform_tx"] = it }

    return map
}