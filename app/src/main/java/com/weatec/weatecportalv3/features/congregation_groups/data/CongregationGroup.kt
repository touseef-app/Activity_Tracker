package com.weatec.weatecportalv3.features.congregation_groups.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 21/05/2025
 */
@Serializable
data class CongregationGroup(
    @SerializedName("group_id")
    val groupId: Int? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("ref_group_type_cd")
    val refGroupTypeCd: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
    @SerializedName("users")
    val users: List<GroupUser>? = null,

    @SerializedName("_method")
    private val _method: String? = "PUT",
)