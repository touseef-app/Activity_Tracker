package com.weatec.weatecportalv3.features.my_account.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoAccessView
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.my_account.presentation.MyAccountScreen
import com.weatec.weatecportalv3.features.my_account.presentation.user_devices_count.UserDevicesCountScreen

fun NavGraphBuilder.myAccountNavGraph(
    navController: NavHostController
) {
    navigation<MyAccountGraph>(startDestination = MyAccount) {
        composable<MyAccount> { backStackEntry ->
            if (!PermissionsManager.canViewModule(Module.MyAccount.List) || !PermissionsManager.canViewModule(
                    Module.MyAccount.View)) {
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

        composable<UserDevicesCount> { backStackEntry ->
            if (!PermissionsManager.canViewModule(Module.DeviceCount.List)) {
                val drawerController = LocalDrawerController.current
                Column {
                    NavBar(
                        title = stringResource(R.string.dashboard),
                        leftIcon = painterResource(R.drawable.hamburger),
                        onLeftClick = { drawerController.open() })
                    NoAccessView()
                }
            } else {
                UserDevicesCountScreen()
            }
        }
    }

}