package com.weatec.weatecportalv3.navigation.tabs

import androidx.annotation.DrawableRes
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.features.dashboard.navigation.DashboardGraph
import com.weatec.weatecportalv3.features.devices.navigation.DevicesGraph
import com.weatec.weatecportalv3.features.users.navigation.UsersGraph
import com.weatec.weatecportalv3.features.incidents.navigation.IncidentsGraph
import com.weatec.weatecportalv3.features.my_account.navigation.MyAccountGraph
import com.weatec.weatecportalv3.features.usage_record.navigation.UsageRecordGraph
import kotlinx.serialization.Serializable


@Serializable
sealed class BottomScreens<T>(
    val name: String,
    @param:DrawableRes val icon: Int,
    val route: T

) {
    @Serializable
    data object MyAccount : BottomScreens<MyAccountGraph>(
        name = "My Account",
        icon = R.drawable.tab_dummy,
        route = MyAccountGraph
    )

    @Serializable
    data object Dashboard : BottomScreens<DashboardGraph>(
        name = "Dashboard",
        icon = R.drawable.tab_dummy,
        route = DashboardGraph
    )

    @Serializable
    data object LocalIncidents : BottomScreens<IncidentsGraph>(
        name = "Incidents",
        icon = R.drawable.tab_incident,
        route = IncidentsGraph
    )

    @Serializable
    data object Usage : BottomScreens<UsageRecordGraph>(
        name = "Usage",
        icon = R.drawable.tab_usage,
        route = UsageRecordGraph
    )

    @Serializable
    data object Devices : BottomScreens<DevicesGraph>(
        name = "Devices",
        icon = R.drawable.tab_devices,
        route = DevicesGraph
    )

    @Serializable
    data object Users : BottomScreens<UsersGraph>(
        name = "Users",
        icon = R.drawable.tab_users,
        route = UsersGraph
    )

}