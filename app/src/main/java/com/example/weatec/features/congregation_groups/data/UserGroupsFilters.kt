package com.example.weatec.features.congregation_groups.data

import com.example.weatec.core.data.StateData
import com.google.gson.annotations.SerializedName


data class UserGroupsFilters(
    val name: String? = null,
){
    fun appliedFiltersCount():Int  {
        val list = listOf(name)
        return list.filter { it != null }.size
    }
}