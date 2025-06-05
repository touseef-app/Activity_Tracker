package com.example.weatec.features.users.presentation.edit_user_screen

import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.weatec.R
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.presentation.SelectableButton
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.features.devices.presentation.user_devices.UserDevicesList
import com.example.weatec.features.users.presentation.user_contacts_screen.UserContactsScreen
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.features.users.presentation.component.ChurchDirectoryLogins
import com.example.weatec.features.users.presentation.component.RulesSpecificToUser
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun EditUserScreen(
    navController: NavHostController,
    viewModel: EditUserViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAddDeviceToUserClick: (Int) -> Unit = {},
    onAssignContactClick: (ContactCategory) -> Unit = {},
    onEditContactClick: (ContactCategory, Contact) -> Unit
) {
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    val selectedTab by viewModel.selectedTab.collectAsState()
//    var selectedTab by remember { mutableStateOf<TabInfo>(TabInfo.UserProfile) }

    LaunchedEffect(savedStateHandle?.get<Pair<ContactCategory, Contact>?>("selected_contact_result")) {
        val result = savedStateHandle?.remove<Pair<ContactCategory, Contact>>("selected_contact_result")
        result?.let { (label, contact) ->
            viewModel.userContactsViewModel.updateUserContact(label, contact)
        }
    }

    LaunchedEffect(savedStateHandle?.get<Pair<ContactCategory, Contact>?>("updated_contact_result")) {
        val result = savedStateHandle?.remove<Pair<ContactCategory, Contact>>("updated_contact_result")
        result?.let { (label, contact) ->
            Log.d("MainClass","updated contact -> ${contact.name}")
            viewModel.userContactsViewModel.setContactForCategory(label, contact)
        }
    }


    Column(
        modifier = Modifier
            .fillMaxHeight()
            ,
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
                onTabSelected = { viewModel.updateSelectedTab(it) }
            )
            Box(
//                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_between_content))
            ) {
                when (selectedTab) {
                    TabInfo.UserProfile -> UserProfile(viewModel)
                    TabInfo.Contacts -> UserContactsScreen(
                        onAssignContactClick = onAssignContactClick,
                        onEditContactClick = onEditContactClick,
                        viewModel =  viewModel.userContactsViewModel)
                    TabInfo.Devices -> UserDevicesList(
                        userId = viewModel.userId,
                        onAddClick =  onAddDeviceToUserClick
                    )

                    TabInfo.DirectoryLogins -> ChurchDirectoryLogins( viewModel.churchDirectoryLoginsViewModel )

                    TabInfo.RulesForUser -> RulesSpecificToUser( viewModel.rulesSpecificToUserViewModel )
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
//            PersonalInformation(viewModel.personalInfoViewModel)
        }

        item {
//            LoginInformation(viewModel.loginInfoViewModel)
        }

        item {
//            OtherInformation(viewModel.otherInfoViewModel)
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
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                        containerColor = Color.Transparent,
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
        icon = R.drawable.ic_name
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
        EditUserScreen(NavHostController(LocalContext.current), onEditContactClick = {contactCategory, contact ->  })
    }
}