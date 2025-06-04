package com.example.weatec.features.incidents.data

import com.example.weatec.core.data.api.User

data class IncidentListFilters(
    val incidentId: String? = null,
    val incidentName: String? = null,
    val user: User? = null,
    val status: IncidentStatus? = null,
    val description: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
) {
    fun appliedFiltersCount():Int  {
        val list = listOf(incidentId,incidentName,user,status,description,startDate,endDate)
        return list.filter { it != null }.size
    }

    companion object {
        const val DATE_FORMAT = "yyyy-MM-dd"
    }
}