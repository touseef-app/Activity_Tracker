package com.example.weatec.features.incidents.data

data class IncidentListFilters(
    val incidentId: String = "",
    val incidentName: String = "",
    val userName: String = "",
    val status: String = "",
    val description: String = "",
    val startDate: String = "21-05-2025",
    val endDate: String = "21-05-2025",
)