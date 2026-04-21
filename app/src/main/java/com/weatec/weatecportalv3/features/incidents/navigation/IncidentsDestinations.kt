package com.weatec.weatecportalv3.features.incidents.navigation

import kotlinx.serialization.Serializable

@Serializable
object IncidentsGraph

@Serializable
data class IncidentsList(
    val filterStatus: String? = null,
    // to receive following params when viewing incidents from edit user page
    val userId: Int? = null,
    val name: String? = null
)

@Serializable
object IncidentsFilter

@Serializable
data class IncidentDetails(
    val id: Int,
    val userId: Int? = null,
    val fromCloseMultiple: Boolean = false,
    val fromDashboardComments: Boolean = false,
    val commentId: Int? = null,
)

@Serializable
data class DeepLinkIncidentDetails(
    val idFromDeepLink: Int,
    val userIdFromState: Int? = null
)

@Serializable
data class DeepLinkCommentOnIncident(
    val incidentId: Int,
    val contactLinkId: Int
)

@Serializable
data class MyIncidentsList(val userId: Int? = null)

@Serializable
data class MyIncidentsFilter(val userId: Int? = null)

@Serializable
object UnreviewedFlags

@Serializable
object CloseMultipleIncidents

@Serializable
data class CloseMultipleIncidentsDetail(val id: Int)

@Serializable
object CloseMultipleIncidentsFilter