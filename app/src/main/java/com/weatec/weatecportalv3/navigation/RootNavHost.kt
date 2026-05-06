package com.weatec.weatecportalv3.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.weatec.weatecportalv3.features.apps.navigation.appsNavGraph
import com.weatec.weatecportalv3.features.reports.navigation.reportsNavGraph
import com.weatec.weatecportalv3.features.roles.navigation.rolesNavGraph
import com.weatec.weatecportalv3.features.auth.navigation.authNavGraph
import com.weatec.weatecportalv3.features.categories.navigation.categoryNavGraph
import com.weatec.weatecportalv3.features.congregation_groups.navigation.congregationNavGraph
import com.weatec.weatecportalv3.features.contacts.navigation.contactsNavGraph
import com.weatec.weatecportalv3.features.dashboard.navigation.dashboardNavGraph
import com.weatec.weatecportalv3.features.device_high_scoring.navigation.deviceHighScoringNavGraph
import com.weatec.weatecportalv3.features.devices.navigation.devicesNavGraph
import com.weatec.weatecportalv3.features.email_templates.navigation.emailTemplatesNavGraph
import com.weatec.weatecportalv3.features.incidents.navigation.incidentsNavGraph
import com.weatec.weatecportalv3.features.installer_source.navigation.installerSourceNavGraph
import com.weatec.weatecportalv3.features.my_account.navigation.myAccountNavGraph
import com.weatec.weatecportalv3.features.scoring_dashboard.navigation.scoringDashboardNavGraph
import com.weatec.weatecportalv3.features.settings.navigation.settingsNavGraph
import com.weatec.weatecportalv3.features.sms_history.navigation.smsHistoryNavGraph
import com.weatec.weatecportalv3.features.system_rules.navigation.rulesNavGraph
import com.weatec.weatecportalv3.features.usage_record.navigation.usageRecordNavGraph
import com.weatec.weatecportalv3.features.users.navigation.usersNavGraph
import com.weatec.weatecportalv3.navigation.tabs.BottomTabsNavigation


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

        incidentsNavGraph(navController, tabsNavController)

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

        smsHistoryNavGraph(navController)

        deviceHighScoringNavGraph(navController)

        scoringDashboardNavGraph(navController)

        emailTemplatesNavGraph(navController)

    }

}


