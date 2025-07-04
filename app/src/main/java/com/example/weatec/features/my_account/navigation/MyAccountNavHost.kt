package com.example.weatec.features.my_account.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.weatec.R
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoAccessView
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.my_account.presentation.MyAccountScreen

fun NavGraphBuilder.myAccountNavGraph(
    navController: NavHostController
) {
    navigation<MyAccountGraph>(startDestination = MyAccount) {
        composable<MyAccount> { backStackEntry ->
            if (!PermissionsManager.canViewModule(Module.MyAccount.List)) {
                val drawerController = LocalDrawerController.current
                Column {
                    NavBar(
                        title = stringResource(R.string.dashboard),
                        leftIcon = painterResource(R.drawable.hamburger),
                        onLeftClick = { drawerController.open() })
                    NoAccessView()
                }
            } else {
                MyAccountScreen()
            }
        }
    }

}