package com.example.weatec.navigation.tabs

import androidx.annotation.DrawableRes
import com.example.weatec.R
import com.example.weatec.features.dashboard.navigation.DashboardGraph
import com.example.weatec.features.dashboard.navigation.UsersGraph
import com.example.weatec.features.usage_record.navigation.UsageRecordGraph
import kotlinx.serialization.Serializable

@Serializable
object DummyScreen1
@Serializable
object DummyScreen2
@Serializable
object DummyScreen3
@Serializable
object DummyScreen4

@Serializable
sealed class BottomScreens<T>(
    val name: String,
    @DrawableRes val icon: Int,
    val route: T

) {

    @Serializable
    data object Dashboard : BottomScreens<DashboardGraph>(
        name = "Dashboard",
        icon = R.drawable.tab_dummy,
        route = DashboardGraph
    )

    @Serializable
    data object LocalIncidents : BottomScreens<DummyScreen1>(
        name = "Incidents",
        icon = R.drawable.tab_incident,
        route = DummyScreen1
    )

    @Serializable
    data object Usage : BottomScreens<UsageRecordGraph>(
        name = "Usage",
        icon = R.drawable.tab_usage,
        route = UsageRecordGraph
    )

    @Serializable
    data object Devices : BottomScreens<DummyScreen3>(
        name = "Devices",
        icon = R.drawable.tab_devices,
        route = DummyScreen3
    )

    @Serializable
    data object Users : BottomScreens<UsersGraph>(
        name = "Users",
        icon = R.drawable.tab_users,
        route = UsersGraph
    )

}