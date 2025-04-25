package com.example.weatec.navigation.tabs

import com.example.weatec.R

sealed interface TabDestination {
    val title: String
    val route: String
    val icon: Int
}

data object Dashboard : TabDestination {
    override val title = "Dashboard"
    override val route = "dashboard"
    override val icon: Int = R.drawable.tab_dummy
}

data object LocalIncidents : TabDestination {
    override val title = "Incidents"
    override val route = "localIncidents"
    override val icon: Int = R.drawable.tab_incident
}

data object Usage : TabDestination {
    override val title = "Usage"
    override val route = "usage"
    override val icon: Int = R.drawable.tab_usage
}

data object Devices : TabDestination {
    override val title = "Devices"
    override val route = "devices"
    override val icon: Int = R.drawable.tab_devices
}

data object Users : TabDestination {
    override val title = "Users"
    override val route = "users"
    override val icon: Int = R.drawable.tab_users
}