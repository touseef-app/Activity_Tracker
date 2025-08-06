package com.example.weatec.features.congregation_groups.navigation

import com.example.weatec.core.domain.ContactCategory
import kotlinx.serialization.Serializable

@Serializable object CongregationGraph

@Serializable object CongregationDefaults

@Serializable data class AssignCongregationContact(val title: String)

@Serializable object UserGroups

@Serializable object UserGroupsFilter

@Serializable object CreateUserGroup

@Serializable data class UserGroupDetails(val groupId: Int?)