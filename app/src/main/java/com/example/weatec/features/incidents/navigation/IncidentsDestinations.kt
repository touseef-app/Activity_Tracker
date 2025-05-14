package com.example.weatec.features.incidents.navigation

import com.example.weatec.features.incidents.data.Incident
import kotlinx.serialization.Serializable

@Serializable object IncidentsGraph

@Serializable object IncidentsListScreen

@Serializable object IncidentsFilterScreen

@Serializable data class IncidentDetailsScreen(val incident: String)

@Serializable object IncidentLogsScreen

@Serializable object IncidentCommentsScreen

@Serializable object EventLogsScreen