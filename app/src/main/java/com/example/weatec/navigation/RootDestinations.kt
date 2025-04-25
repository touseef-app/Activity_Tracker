package com.example.weatec.navigation

sealed interface RootDestination {
    val route: String
}

data object Splash : RootDestination {
    override val route = "splash"
}

data object AuthNav : RootDestination {
    override val route = "auth"
}

data object TabsNav : RootDestination {
    override val route = "bottomTabs"
}

data object LocalIncidents : RootDestination {
    override val route = "LocalIncidents"
}

