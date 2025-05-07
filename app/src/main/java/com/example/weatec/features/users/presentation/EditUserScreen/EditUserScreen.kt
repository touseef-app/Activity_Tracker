package com.example.weatec.features.users.presentation.EditUserScreen

import android.R.attr.textStyle
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.SelectableButton
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.UserDevices.UserDevicesList
import com.example.weatec.features.users.presentation.UserContactsScreen.UserContactsScreen
import com.example.weatec.features.users.presentation.component.LoginInformation
import com.example.weatec.features.users.presentation.component.OtherInformation
import com.example.weatec.features.users.presentation.component.PersonalInformation
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.features.devices.presentation.components.DeviceInfoCard
import com.example.weatec.features.users.data.ChurchDirectoryLogin
import com.example.weatec.features.users.data.UserRules
import com.example.weatec.features.users.presentation.component.ChurchDirectoryLogins
import com.example.weatec.features.users.presentation.component.IconAndTextRow
import com.example.weatec.features.users.presentation.component.RulesSpecificToUser
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun EditUserScreen(
    viewModel: EditUserViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAddDeviceToUserClick: () -> Unit = {}
) {

    var selectedTab by remember { mutableStateOf<TabInfo>(TabInfo.UserProfile) }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.edit_user), onLeftClick = {
            onBackClick()
        })

        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TabView(
                listOf(
                    TabInfo.UserProfile,
                    TabInfo.Devices,
                    TabInfo.Contacts,
                    TabInfo.DirectoryLogins,
                    TabInfo.RulesForUser,
                ),
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it }
            )
            Box(
//                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_between_content))
            ) {
                when (selectedTab) {
                    TabInfo.UserProfile -> UserProfile(viewModel)
                    TabInfo.Contacts -> UserContactsScreen()
                    TabInfo.Devices -> UserDevicesList(
                        listOf(
                            Device("Ernest G. Martion", "Online"),
                            Device("Ernest G. Martion", "Offline"),
                            Device("Ernest G. Martion", "Online"),
                        ),
                        onAddDeviceToUserClick
                    )

                    TabInfo.DirectoryLogins -> ChurchDirectoryLogins(
                        listOf(
                            ChurchDirectoryLogin(
                                deviceName = "asdwqd2ewdqweqdw",
                                firstUseDate = "06-20-2023 4:18 AM",
                                lastAuthDate = "06-20-2023 4:18 AM",
                                tokenExpiryDate = "06-20-2023 4:18 AM"
                            ),
                            ChurchDirectoryLogin(
                                deviceName = "asdwqd2ewdqweqdw",
                                firstUseDate = "06-20-2023 4:18 AM",
                                lastAuthDate = "06-20-2023 4:18 AM",
                                tokenExpiryDate = "06-20-2023 4:18 AM"
                            )
                        )
                    )

                    TabInfo.RulesForUser -> RulesSpecificToUser(
                        listOf(
                            UserRules(),
                            UserRules(),
                            UserRules(),
                            UserRules(),
                            UserRules()
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun UserProfile(viewModel: EditUserViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {

        item {}

        item {
            PersonalInformation(viewModel.personalInfoViewModel)
        }

        item {
            LoginInformation(viewModel.loginInfoViewModel)
        }

        item {
            OtherInformation(viewModel.otherInfoViewModel)
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppOutlinedFilledButton(
                    text = "Relocate",
                    modifier = Modifier.weight(1f)
                ) {
                }

                AppOutlinedFilledButton(
                    text = "Delete",
                    modifier = Modifier.weight(1f),
                    textStyle = MaterialTheme.typography.headlineLarge.merge(
                        color = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.error,
                    )
                ) {

                }
            }
        }

        item {
            AppFilledButton(
                text = stringResource(id = R.string.save),
                modifier = Modifier
                    .fillMaxWidth()
            ) {

            }
        }
    }
}

sealed class TabInfo(val name: String, @DrawableRes val icon: Int) {
    data object UserProfile : TabInfo(
        name = "User Profile",
        icon = R.drawable.ic_user_profile
    )

    data object Devices : TabInfo(
        name = "Devices",
        icon = R.drawable.ic_user_devices
    )

    data object Contacts : TabInfo(
        name = "Contacts",
        icon = R.drawable.ic_user_contacts
    )

    data object RulesForUser : TabInfo(
        name = "Rules specific\nto user",
        icon = R.drawable.ic_rules_user
    )

    data object DirectoryLogins : TabInfo(
        name = "Church Directory\nLogins",
        icon = R.drawable.dash_wmrc
    )
}

@Composable
private fun TabView(
    tabs: List<TabInfo>,
    selectedIndex: TabInfo,
    onTabSelected: (TabInfo) -> Unit
) {
    CustomElevatedCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {
            tabs.forEachIndexed { index, info ->
                val isSelected = info.name == selectedIndex.name
                SelectableButton(
                    modifier = Modifier.weight(1f),
                    text = info.name,
                    icon = info.icon,
                    selected = isSelected
                ) {
                    onTabSelected(info)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        EditUserScreen()
    }
}