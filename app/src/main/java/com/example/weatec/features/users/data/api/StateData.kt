package com.example.weatec.features.users.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 21/05/2025
 */
data class StateData(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("abbreviation")
    val abbreviation: String? = null,
)