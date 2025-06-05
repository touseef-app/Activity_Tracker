package com.example.weatec.features.users.navigation

import com.example.weatec.core.domain.ContactCategory
import kotlinx.serialization.Serializable


@Serializable object UsersGraph

@Serializable
data class UsersList(val fromDashboard: String = "")

@Serializable object UsersFilter

@Serializable object AddUser

@Serializable data class AssignContact(val contactLabel: ContactCategory)

@Serializable data class EditContact(val contactCategory: ContactCategory, val contactJson: String)

@Serializable data class EditUser(val userId: Int)