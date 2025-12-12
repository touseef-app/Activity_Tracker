package com.weatec.weatecportalv3.features.users.navigation

import com.weatec.weatecportalv3.core.domain.ContactCategory
import kotlinx.serialization.Serializable


@Serializable object UsersGraph

@Serializable
data class UsersList(val fromDashboard: String = "")

@Serializable object UsersFilter

@Serializable object AddUser

@Serializable data class AssignContact(val contactLabel: ContactCategory, val fromAddUserScreen: Boolean = false, val contactJson: String? = null)

@Serializable data class EditContact(val contactCategory: ContactCategory, val contactJson: String)

@Serializable data class EditUser(val userId: Int)