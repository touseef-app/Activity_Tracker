package com.weatec.weatecportalv3.core.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 07/05/2025
 */
data class ApiResponse<T>(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    var data: T,
    @SerializedName("meta")
    var meta: ServiceMeta? = null
): BaseResponse()

class NoData