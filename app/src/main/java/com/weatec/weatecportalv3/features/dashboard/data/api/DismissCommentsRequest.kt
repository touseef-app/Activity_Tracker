package com.weatec.weatecportalv3.features.dashboard.data.api

import com.google.gson.annotations.SerializedName

class DismissCommentsRequest(
    @SerializedName("comment_ids")
    val commentIds: List<Int>
)