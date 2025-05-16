package com.example.weatec.features.users.navigation

import kotlinx.serialization.Serializable


@Serializable object UsersGraph

@Serializable object UsersList

@Serializable object UsersFilter

@Serializable object AddUser

@Serializable data class AssignContact(val contactLabel: String)

@Serializable object NewContact

@Serializable object EditUser