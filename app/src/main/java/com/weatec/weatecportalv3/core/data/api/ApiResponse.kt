package com.weatec.weatecportalv3.core.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 07/05/2025
 */
@Serializable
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