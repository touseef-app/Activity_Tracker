package com.weatec.weatecportalv3.features.congregation_groups.data

import com.google.gson.annotations.SerializedName


data class DivisionAccess(
    @SerializedName("all_groups")
    val allGroups: List<Division> = emptyList(),
    @SerializedName("selected")
    val selected: List<Division> = emptyList()
)

data class Division(
    @SerializedName("label")
    val label: String? = null,
    @SerializedName("value")
    val value: String? = null,
    @SerializedName("cancelable")
    var cancelable: Boolean = false
)
