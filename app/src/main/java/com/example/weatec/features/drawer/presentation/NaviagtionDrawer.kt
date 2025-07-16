package com.example.weatec.features.drawer.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.weatec.MainViewModel
import com.example.weatec.R
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.apps.navigation.AppsList
import com.example.weatec.features.congregation_groups.navigation.CongregationDefaults
import com.example.weatec.features.contacts.navigation.ContactsList
import com.example.weatec.features.incidents.navigation.MyIncidentsList
import com.example.weatec.features.roles.navigation.RolesList
import com.example.weatec.features.incidents.navigation.UnreviewedFlags
import com.example.weatec.features.my_account.navigation.MyAccount
import com.example.weatec.navigation.TabsNav
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.collections.forEachIndexed
import kotlin.collections.indexOfFirst


sealed class DrawerItem(val title: String, @DrawableRes val icon: Int, val route: String) {
    object Dashboard : DrawerItem("Home", R.drawable.drawer_dshboard, TabsNav.toString())
    object MyIncidents : DrawerItem("My Incidents", R.drawable.drawer_incidents, "Incidents")
    object Contacts : DrawerItem(
        "Contacts",
        R.drawable.drawer_contacts,
        ContactsList.toString()
    )

    object Apps : DrawerItem("Apps", R.drawable.drawer_apps, "Apps")
    object Roles : DrawerItem("Roles", R.drawable.ic_role_setting, "Roles")
    object MyAccount : DrawerItem("My Account", R.drawable.tab_my_account, "MyAccount")
    object UnreviewedFlags : DrawerItem(
        "Unreviewed Flags",
        R.drawable.drawer_apps,
        com.example.weatec.features.incidents.navigation.UnreviewedFlags.toString()
    )
    object CongregationDefaults : DrawerItem("Congregation Defaults", R.drawable.ic_congregation, "CongregationDefaults")
    object Logout : DrawerItem("Logout", R.drawable.drawer_logout, "Logout")
}

@Composable
fun Drawer(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    content: @Composable () -> Unit
) {

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }

    val drawerItems = listOf(
        DrawerItem.Dashboard,
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.UnreviewedFlags.List)) DrawerItem.UnreviewedFlags else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.MyIncidents.List)) DrawerItem.MyIncidents else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Contacts.List)) DrawerItem.Contacts else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Apps.List)) DrawerItem.Apps else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Roles.List)) DrawerItem.Roles else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.Dashboard.List) && PermissionsManager.canViewModule(
                Module.MyAccount.List
            )
        ) DrawerItem.MyAccount else null
    ) + listOfNotNull(
        if (PermissionsManager.canViewModule(Module.CongregationDefaults.List)) DrawerItem.CongregationDefaults else null
    ) + listOf(
        DrawerItem.Logout
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""
    val selectedItemIndex = drawerItems.indexOfFirst {
        currentRoute.contains(
            it.route.substringAfterLast('$').substringBefore('@')
        )
    }

    CompositionLocalProvider(LocalDrawerController provides drawerController) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = {
                            scope.launch { drawerState.close() }
                        })
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(end = 80.dp)
                    ) {
                        ModalDrawerSheet(drawerState, Modifier.fillMaxHeight()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                Image(
                                    painterResource(R.drawable.logo_drawer),
                                    contentDescription = "",
                                    modifier = Modifier
                                        .height(76.dp)
                                        .fillMaxWidth(),
                                    contentScale = ContentScale.FillHeight
                                )

                                drawerItems.forEachIndexed { index, item ->
                                    NavigationDrawerItem(item, index == selectedItemIndex) {
                                        when (drawerItems[index]) {
                                            DrawerItem.Dashboard -> {
                                                navController.navigate(TabsNav) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.Contacts -> {
                                                navController.navigate(ContactsList) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.MyIncidents -> {
                                                navController.navigate(MyIncidentsList(AppState.currentUser.value?.userId)) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.Apps -> {
                                                navController.navigate(AppsList) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.Roles -> {
                                                navController.navigate(RolesList) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.MyAccount -> {
                                                navController.navigate(MyAccount) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.UnreviewedFlags -> {
                                                navController.navigate(UnreviewedFlags) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.CongregationDefaults -> {
                                                navController.navigate(CongregationDefaults) {
                                                    popUpTo(navController.graph.startDestinationId) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }

                                            DrawerItem.Logout -> {
                                                mainViewModel.logOutUser()
                                            }

                                            else -> { // Note the block
                                                print("x is neither 1 nor 2")
                                            }
                                        }
                                        scope.launch { drawerState.close() }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            gesturesEnabled = false,
            content = content
        )
    }
}

@Composable
private fun NavigationDrawerItem(
    item: DrawerItem, selected: Boolean,
    onItemSelected: () -> Unit
) {
    CustomElevatedCard(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        NavigationDrawerItem(
            label = { Text(item.title) },
            selected = selected,
            icon = {
                Icon(
                    painterResource(item.icon),
                    contentDescription = null,
                    modifier = Modifier
                        .width(20.dp)
                        .height(20.dp)
                )
            },
            shape = RectangleShape,
            colors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                unselectedContainerColor = MaterialTheme.colorScheme.surface,
                selectedIconColor = Color.White,
                unselectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = Color.White
            ),
            onClick = { onItemSelected() },
        )
    }
}

class DrawerController(
    private val drawerState: DrawerState,
    private val scope: CoroutineScope
) {
    fun open() {
        scope.launch { drawerState.open() }
    }

    fun close() {
        scope.launch { drawerState.close() }
    }
}

val LocalDrawerController = staticCompositionLocalOf<DrawerController> {
    error("No DrawerController provided")
}