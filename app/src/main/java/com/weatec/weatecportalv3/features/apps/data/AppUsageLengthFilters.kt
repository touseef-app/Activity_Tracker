package com.weatec.weatecportalv3.features.apps.data


data class AppUsageLengthFilters(
    val name: String? = null,
    val id: String? = null,
    val packageName: String? = null,
    val timeSpent: String? = null,
    val eventDate: String? = null,

    ) {
    fun appliedFiltersCount(): Int {
        val list = listOf(
            name,
            id,
            packageName,
            timeSpent,
            eventDate
        )
        return list.filter { it != null }.size
    }
}