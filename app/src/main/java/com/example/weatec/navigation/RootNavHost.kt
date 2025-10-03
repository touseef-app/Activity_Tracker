package com.example.weatec.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatec.features.apps.navigation.appsNavGraph
import com.example.weatec.features.reports.navigation.reportsNavGraph
import com.example.weatec.features.roles.navigation.rolesNavGraph
import com.example.weatec.features.auth.navigation.authNavGraph
import com.example.weatec.features.categories.navigation.categoryNavGraph
import com.example.weatec.features.congregation_groups.navigation.congregationNavGraph
import com.example.weatec.features.contacts.navigation.contactsNavGraph
import com.example.weatec.features.dashboard.navigation.dashboardNavGraph
import com.example.weatec.features.device_high_scoring.navigation.deviceHighScoringNavGraph
import com.example.weatec.features.devices.navigation.devicesNavGraph
import com.example.weatec.features.email_templates.navigation.emailTemplatesNavGraph
import com.example.weatec.features.incidents.navigation.incidentsNavGraph
import com.example.weatec.features.installer_source.navigation.installerSourceNavGraph
import com.example.weatec.features.my_account.navigation.myAccountNavGraph
import com.example.weatec.features.scoring_dashboard.navigation.scoringDashboardNavGraph
import com.example.weatec.features.settings.navigation.settingsNavGraph
import com.example.weatec.features.system_rules.navigation.rulesNavGraph
import com.example.weatec.features.usage_record.navigation.usageRecordNavGraph
import com.example.weatec.features.users.navigation.usersNavGraph
import com.example.weatec.navigation.tabs.BottomTabsNavigation


@Composable
fun RootNavHost(
    navController: NavHostController, startDestination: Any, modifier: Modifier = Modifier
) {
    val tabsNavController = rememberNavController()

    NavHost(
        navController = navController, startDestination = startDestination, modifier = modifier
    ) {

        authNavGraph(navController)

        composable<TabsNav> {
            BottomTabsNavigation(tabsNavController, navController)
        }

        dashboardNavGraph(navController, tabsNavController = tabsNavController)

        incidentsNavGraph(navController)

        usageRecordNavGraph(navController)

        devicesNavGraph(navController, tabsNavController)

        usersNavGraph(navController, tabsNavController)

        contactsNavGraph(navController)

        appsNavGraph(navController)

        rolesNavGraph(navController)

        myAccountNavGraph(navController)

        congregationNavGraph(navController)

        installerSourceNavGraph(navController)

        categoryNavGraph(navController)

        settingsNavGraph(navController)

        reportsNavGraph(navController)

        rulesNavGraph(navController)

        deviceHighScoringNavGraph(navController)

        scoringDashboardNavGraph(navController)

        emailTemplatesNavGraph(navController)

    }

}


