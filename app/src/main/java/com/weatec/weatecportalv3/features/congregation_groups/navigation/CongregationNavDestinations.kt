package com.weatec.weatecportalv3.features.congregation_groups.navigation

import kotlinx.serialization.Serializable

@Serializable object CongregationGraph

@Serializable object CongregationDefaults

@Serializable data class AssignCongregationContact(val title: String)

@Serializable object UserGroups

@Serializable object UserGroupsFilter

@Serializable object CreateUserGroup

@Serializable data class UserGroupDetails(val groupId: Int?)