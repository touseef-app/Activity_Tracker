package com.example.weatec.navigation.tabs

import androidx.annotation.DrawableRes
import com.example.weatec.R
import com.example.weatec.features.dashboard.navigation.DashboardGraph
import com.example.weatec.features.devices.navigation.DevicesGraph
import com.example.weatec.features.users.navigation.UsersGraph
import com.example.weatec.features.incidents.navigation.IncidentsGraph
import com.example.weatec.features.my_account.navigation.MyAccountGraph
import com.example.weatec.features.usage_record.navigation.UsageRecordGraph
import kotlinx.serialization.Serializable


@Serializable
sealed class BottomScreens<T>(
    val name: String,
    @DrawableRes val icon: Int,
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