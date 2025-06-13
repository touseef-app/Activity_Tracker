package com.example.weatec.features.users.presentation.edit_user_screen

import android.util.Log
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.core.presentation.SelectableButton
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.features.devices.presentation.user_devices.UserDevicesList
import com.example.weatec.features.users.presentation.user_contacts_screen.UserContactsScreen
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.domain.ContactCategory
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.utils.MinimumCharacterValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.features.devices.presentation.add_device_to_user.DeviceTypeSelectorDialog
import com.example.weatec.features.devices.presentation.device_details_screen.RecordDeleted
import com.example.weatec.features.devices.presentation.devices_list.DeviceType
import com.example.weatec.features.users.presentation.component.ChurchDirectoryLogins
import com.example.weatec.features.users.presentation.component.LoginInformation
import com.example.weatec.features.users.presentation.component.OtherInformation
import com.example.weatec.features.users.presentation.component.PersonalInformation
import com.example.weatec.features.users.presentation.component.RulesSpecificToUser
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditUserScreen(
    navController: NavHostController,
    viewModel: EditUserViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAddDeviceToUserClick: (Int) -> Unit = {},
    onEditDeviceClick: (Int) -> Unit = {},
    onAssignContactClick: (ContactCategory) -> Unit = {},
    onEditContactClick: (ContactCategory, Contact) -> Unit
) {
    val context = LocalContext.current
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

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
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

        Box(modifier = Modifier.fillMaxSize()) {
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
                            viewModel = viewModel.userContactsViewModel
                        )

                        TabInfo.Devices -> UserDevicesList(
                            userId = viewModel.userId,
                            onAddClick = onAddDeviceToUserClick,
                            onEditDeviceClick = onEditDeviceClick,
                        )

                        TabInfo.DirectoryLogins -> ChurchDirectoryLogins(viewModel.churchDirectoryLoginsViewModel)

                        TabInfo.RulesForUser -> RulesSpecificToUser(viewModel.rulesSpecificToUserViewModel)
                    }
                }
            }

            // Loader overlay that blocks interaction
            if (viewModel.showLoader.value) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
        }
    }
}

@Composable
private fun UserProfile(viewModel: EditUserViewModel) {
    var reason = remember { mutableStateOf("") }
    val showReasonDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {

        item {}

        item {
            PersonalInformation(
                viewModel.personalInfoViewModel,
                false,
                {}
            )
        }

        item {
            LoginInformation(
                viewModel.loginInfoViewModel,
                false,
                {}
                )
        }

        item {
            OtherInformation(
                viewModel.otherInfoViewModel,
                {}
            )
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
                    showReasonDialog.value = true
                }
            }
        }

        item {
            AppFilledButton(
                text = stringResource(id = R.string.save),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                viewModel.updateUser()
            }
        }
    }
    DeleteUserDialog(
        showDialog = showReasonDialog.value,
        value = reason.value,
        onValueChange = { value -> reason.value = value},
        onDismiss = {
            showReasonDialog.value = false
            reason.value = ""
                    },
        onConfirm = {
            showDeleteDialog.value = true
        }
    )

    if (showDeleteDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Yes, delete it!",
            cancelTitle = "No cancel!",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showDeleteDialog.value = false
                showReasonDialog.value = false
                viewModel.deleteUser()
            },
            onCancel = {
                showReasonDialog.value = false
                showDeleteDialog.value = false

                reason.value = ""
            })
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


@Composable
fun DeleteUserDialog(
    value: String,
    onValueChange: (String) -> Unit,
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    actionColor: Color = MaterialTheme.colorScheme.error,
) {
    var isSubmitted = remember { mutableStateOf(false) }
    if (showDialog) {

        Dialog(
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = onDismiss
        ) {
            Column(
                modifier = Modifier
                    .padding(
                        start = dimensionResource(R.dimen.padding_5),
                        end = dimensionResource(R.dimen.padding_5),
                        bottom = dimensionResource(R.dimen.padding_20),
                        top = dimensionResource(R.dimen.padding_10),
                    )
                    .background(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.padding_20)),
                        color = MaterialTheme.colorScheme.surface
                    )
                    .padding(
                        start = dimensionResource(R.dimen.padding_20),
                        end = dimensionResource(R.dimen.padding_20),
                        top = dimensionResource(R.dimen.padding_20),
                        bottom = dimensionResource(R.dimen.padding_30),
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {


                Text(
                    text = "Please provide a reason to delete the user and confirm the action.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.W800
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_30)))

                FormTextField(
                    value = value,
                    onValueChange = {
                        onValueChange(it)
                    },
                    label = "Reason To Delete The User*",
                    validator = MinimumCharacterValidator(16, "Please enter at least 16 characters!"),
                    isFormSubmit = isSubmitted.value,
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
                    AppFilledButton(
                        modifier = Modifier
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = actionColor
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        text = "Delete this user",
                        onClick = {
                            isSubmitted.value = true
                            if (MinimumCharacterValidator(16,"").validate(value).isValid){
                                onConfirm()
                            }
                        }
                    )
                    AppOutlinedFilledButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        textStyle = MaterialTheme.typography.headlineLarge.merge(
                            color = LocalColors.current.textFieldHint
                            ),
                    border = BorderStroke(
                    width = 2.dp,
                    color = LocalColors.current.textFieldHint,
                    ),
                        text = "Cancel",
                        contentPadding = PaddingValues(0.dp),
                        onClick = { onDismiss() }
                    )
                }
            }
        }

        /*AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Select Device Type") },
            text = {
                Column {
                    FlowRow(*//*verticalAlignment = Alignment.CenterVertically*//*) {

                        DeviceType.entries.forEach{ type ->
                            Row(Modifier.padding(end = 10.dp)) {
                                RadioButton(
                                    selected = selectedOption == type,
                                    onClick = { onDeviceTypeChange(type) }
                                )
                                Text(type.displayName)
                            }
                        }

                    }
                }
            },
            confirmButton = {
                AppOutlinedFilledButton(
                    modifier = Modifier
//                        .weight(1f)
                        .height(40.dp),
                    text = "Assign device to user",
                    contentPadding = PaddingValues(0.dp),
                    onClick = { onDismiss() }
                )
            },
            dismissButton = {
                AppOutlinedFilledButton(
                    modifier = Modifier
//                        .weight(1f)
                        .height(40.dp),
                    text = "Cancel",
                    contentPadding = PaddingValues(0.dp),
                    onClick = { onDismiss() }
                )
            }
        )*/
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        EditUserScreen(NavHostController(LocalContext.current), onEditContactClick = {contactCategory, contact ->  })
    }
}