package com.example.weatec.features.users.navigation

import kotlinx.serialization.Serializable


@Serializable object UsersGraph

@Serializable
data class UsersList(val fromDashboard: String = "")

@Serializable object UsersFilter

@Serializable object AddUser

@Serializable data class AssignContact(val contactLabel: String)

@Serializable object NewContact

@Serializable object EditUser