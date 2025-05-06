package com.example.weatec.features.dashboard.navigation

import kotlinx.serialization.Serializable


@Serializable object UsersGraph

@Serializable object UsersListScreen

@Serializable object UsersFilterScreen

@Serializable object AddUserScreen

@Serializable data class AssignContactScreen(val contactLabel: String)

@Serializable object NewContactScreen

@Serializable object EditUserScreen