package com.weatec.weatecportalv3.features.apps.data.api

import com.google.gson.annotations.SerializedName
import com.weatec.weatecportalv3.core.utils.AppConstants
import kotlinx.serialization.Serializable

@Serializable
data class GetAppUsageLengthRequest(
    @SerializedName("app_name_tx")
    val name: String? = null,
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("app_package_name")
    val packageName: String? = null,
    @SerializedName("time_spent_s")
    val timeSpent: String? = null,
    @SerializedName("event_dt")
    val eventDate: String? = null,
    @SerializedName("page")
    val page: Int? = null,
    @SerializedName("per_page")
    val perPage: Int? = AppConstants.PER_PAGE,
)