package com.example.weatec.features.incidents.navigation

import kotlinx.serialization.Serializable

@Serializable object IncidentsGraph

@Serializable object IncidentsList

@Serializable object IncidentsFilter

@Serializable object IncidentDetails//(val incident: String)

@Serializable object IncidentLogs

@Serializable
data class IncidentComments(val openedFromDashboard: Boolean = false)

@Serializable object EventLogs