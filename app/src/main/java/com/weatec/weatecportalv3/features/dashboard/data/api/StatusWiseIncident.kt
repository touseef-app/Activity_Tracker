package com.weatec.weatecportalv3.features.dashboard.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 13/05/2025
 */
data class StatusWiseIncident(
    @SerializedName("waitingforwmrccount")
    val waitingForWMRCCount: Int? = null,
    @SerializedName("waitingfordeaconcount")
    val waitingForDeaconCount: Int? = null,
    @SerializedName("waitingforadmincount")
    val waitingForAdminCount: Int? = null,
    @SerializedName("awaitingusercommentcount")
    val awaitingUserCommentCount: Int? = null,
    @SerializedName("opencount")
    val openCount: Int? = null,
)