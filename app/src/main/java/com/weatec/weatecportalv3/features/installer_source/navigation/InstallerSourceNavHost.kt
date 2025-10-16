package com.weatec.weatecportalv3.features.installer_source.navigation

import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.features.installer_source.presentation.InstallerSourceScreen

fun NavGraphBuilder.installerSourceNavGraph(
    navController: NavHostController
) {
    navigation<InstallerSourceGraph>(startDestination = InstallerSource) {
        composable<InstallerSource> { backStackEntry ->
            val title = stringResource(R.string.add_wmrc_contact_title)
            InstallerSourceScreen()
        }

//        composable<AssignCongregationContact> { backStackEntry ->
//            val obj: AssignCongregationContact = backStackEntry.toRoute()
//            AssignContactScreen(
//                navController = navController,
//                title = obj.title,
//                contactLabel = ContactCategory.WMRC,
//                showWMRCFilters = true,
//                onBackClick = {
//                    navController.popBackStack()
//                },
//                onAddNewClick = {
//                    navController.navigate(NewContact)
//                }
//            )
//        }
    }

}