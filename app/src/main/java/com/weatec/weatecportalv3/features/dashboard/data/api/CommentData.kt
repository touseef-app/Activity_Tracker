package com.weatec.weatecportalv3.features.dashboard.data.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

/**
 * Created by Touseef Zia on 15/05/2025
 */
@Serializable
data class CommentData(
    @SerializedName("comment_id")
    val commentId: Int? = null,
    @SerializedName("linkedincident_id")
    val linkedIncidentId: Int? = null,
    @SerializedName("creatbyuser_id")
    val createByUserId: Int? = null,
    @SerializedName("creat_by")
    val createdBy: Int? = null,
    @SerializedName("user_name")
    val commentedBy: String? = null,
    @SerializedName("activ_yn")
    val activeYN: String? = null,
    @SerializedName("comment_tx")
    val comment: String? = null,
    @SerializedName("incidentname_tx")
    val incidentName: String? = null,
    @SerializedName("ref_status_cd")
    val refStatusCd: String? = null,
    @SerializedName("name_tx")
    val name: String? = null,
    @SerializedName("ref_user_cd")
    val refUserCd: String? = null,
    @SerializedName("creat_dt")
    val createdAt: String? = null,
)