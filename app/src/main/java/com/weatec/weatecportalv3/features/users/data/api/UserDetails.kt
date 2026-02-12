package com.weatec.weatecportalv3.features.users.data.api

import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.features.congregation_groups.data.LinkDetail
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 12/06/2025
 */
@Serializable
data class UserDetails(
    @SerializedName("activ_yn")
    val activeYn: String?,
    @SerializedName("primary_congregation")
    val primaryCongregation: String?,
    @SerializedName("group_id")
    val groupId: Int?,
    @SerializedName("mod_by")
    val modBy: Int?,
    @SerializedName("mod_dt")
    val modAt: String?,
    @SerializedName("user_id")
    val userId: Int?,
    @SerializedName("group")
    val group: CongregationGroup?,
    @SerializedName("user")
    val user: User?,
    @SerializedName("group_contact_w_m_r_c")
    val groupContactWmrc: LinkDetail? = null,
)