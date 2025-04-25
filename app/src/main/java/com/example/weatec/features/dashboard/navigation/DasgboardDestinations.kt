package com.example.weatec.features.dashboard.navigation

import com.example.weatec.features.auth.navigation.AuthDestination

sealed interface DashboardDestination {
    val route: String
}

data object DashboardScreen : DashboardDestination {
    override val route = "dashboardScreen"
}
