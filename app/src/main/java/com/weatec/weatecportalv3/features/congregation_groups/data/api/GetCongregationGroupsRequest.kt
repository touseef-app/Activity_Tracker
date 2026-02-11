package com.weatec.weatecportalv3.features.congregation_groups.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 21/05/2025
 */
@Serializable
data class GetCongregationGroupsRequest(
    @SerializedName("activ_yn")
    val activeYN: String?,
    @SerializedName("pagination")
    val pagination: String? = "false",
    @SerializedName("ref_group_type_cd")
    val refGroupTypeCd: String?,
    @SerializedName("order")
    val order: String? = null,
    @SerializedName("sort")
    val sort: String? = null,
)
