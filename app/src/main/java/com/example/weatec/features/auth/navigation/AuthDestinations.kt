package com.example.weatec.features.auth.navigation


sealed interface AuthDestination {
    val route: String
}

data object Login : AuthDestination {
    override val route = "login"
}

data object Register : AuthDestination {
    override val route = "register"
}