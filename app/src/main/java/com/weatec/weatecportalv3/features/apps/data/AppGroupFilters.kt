package com.weatec.weatecportalv3.features.apps.data


data class AppGroupFilters(
    val groupName: String? = null,
    val groupID: String? = null,

    ) {
    fun appliedFiltersCount(): Int {
        val list = listOf(
            groupName,
            groupID,
        )
        return list.filter { it != null }.size
    }
}