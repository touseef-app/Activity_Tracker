package com.example.weatec.core.data.api

import com.google.gson.annotations.SerializedName

/**
 * Created by Touseef Zia on 20/05/2025
 */

data class Role(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("name")
    val name: String? = null,
)