package com.weatec.weatecportalv3.features.congregation_groups.data


data class UserGroupsFilters(
    val name: String? = null,
){
    fun appliedFiltersCount():Int  {
        val list = listOf(name)
        return list.filter { it != null }.size
    }
}