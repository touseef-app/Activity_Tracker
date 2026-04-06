package com.weatec.weatecportalv3.features.users.presentation.edit_user_screen

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.core.presentation.SelectableButton
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.features.devices.presentation.user_devices.UserDevicesList
import com.weatec.weatecportalv3.features.users.presentation.user_contacts_screen.UserContactsScreen
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.MinimumCharacterValidator
import com.weatec.weatecportalv3.features.users.presentation.component.ChurchDirectoryLogins
import com.weatec.weatecportalv3.features.users.presentation.component.LoginInformation
import com.weatec.weatecportalv3.features.users.presentation.component.OtherInformation
import com.weatec.weatecportalv3.features.users.presentation.component.PersonalInformation
import com.weatec.weatecportalv3.features.users.presentation.component.RulesSpecificToUser
import com.weatec.weatecportalv3.features.users.presentation.component.UserAssignedApps
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun EditUserScreen(
    navController: NavHostController,
    viewModel: EditUserViewModel = hiltViewModel(),
    onGoToIncident: (Int, String) -> Unit,
    onBackClick: () -> Unit = {},
    onAddDeviceToUserClick: (Int) -> Unit = {},
    onEditDeviceClick: (Int) -> Unit = {},
    onAssignContactClick: (ContactCategory) -> Unit = {},
    onEditContactClick: (ContactCategory, Contact) -> Unit
) {
    val context = LocalContext.current
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    val selectedTab by viewModel.selectedTab.collectAsState()
    val showDeleteDialog = remember { mutableStateOf(false) }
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
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.relocateUiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    navController.popBackStack()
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
        showDeleteDialog.value
        NavBar(
            stringResource(id = R.string.edit_user),
            onLeftClick = { onBackClick() },
            rightView = {
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                    if (PermissionsManager.canViewModule(Module.Users.Delete)) {
                        IconButton(
                            onClick = {
                                if (!viewModel.showLoader.value) {
                                    showDeleteDialog.value = true
                                }
                            },
                            modifier = Modifier.size(24.dp),
                            content = {
                                Image(
                                    painterResource(R.drawable.ic_trash),
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(20.dp),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                                )
                            }
                        )
                    }
                }
            }
        )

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
                        TabInfo.Contacts
                    ) + listOfNotNull(if (PermissionsManager.canViewModule(Module.UsersAssignedAppList.List)) TabInfo.UserSpecificApp else null)
                            + listOfNotNull(if (PermissionsManager.canViewModule(Module.Users.ViewCdl)) TabInfo.DirectoryLogins else null) + listOf(
                        TabInfo.RulesForUser
                    ),
                    selectedIndex = selectedTab,
                    onTabSelected = { viewModel.updateSelectedTab(it) }
                )
                Box(
                    //                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_between_content))
                ) {
                    when (selectedTab) {
                        TabInfo.UserProfile -> UserProfile(viewModel, onGoToIncident, showDeleteDialog)
                        TabInfo.Contacts -> UserContactsScreen(
                            onAssignContactClick = onAssignContactClick,
                            onEditContactClick = onEditContactClick,
                            viewModel = viewModel.userContactsViewModel
                        )

                        TabInfo.UserSpecificApp -> UserAssignedApps(
                            viewModel.userAssignedAppsViewModel
                        )

                        TabInfo.Devices -> UserDevicesList(
                            userId = viewModel.userId,
                            onAddClick = onAddDeviceToUserClick,
                            onEditDeviceClick = onEditDeviceClick,
                        )

                        TabInfo.DirectoryLogins -> ChurchDirectoryLogins(viewModel.churchDirectoryLoginsViewModel)

                        TabInfo.RulesForUser -> RulesSpecificToUser(viewModel.rulesSpecificToUserViewModel)

                        else -> NoContentView("", painterResource(R.drawable.tab_incident))
                    }
                }
            }

            // Loader overlay that blocks interaction of TabView and selected Tab
            if (viewModel.showLoader.value) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(Unit) {}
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
private fun UserProfile(viewModel: EditUserViewModel, onGoToIncident: (Int, String) -> Unit, showDeleteDialog : MutableState<Boolean>) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val reason = remember { mutableStateOf("") }
    val showReasonDialog = remember { mutableStateOf(false) }
//    val showDeleteDialog = remember { mutableStateOf(false) }
    val showRelocateDialog = remember { mutableStateOf(false) }
    val showDivisionAccessDialogue = remember { mutableStateOf(false) }
    val showCongregationDialog = remember { mutableStateOf(false) }

    val loginInfo by viewModel.loginInfoViewModel::loginInfo
    val user by viewModel.userToEdit.collectAsState()
    val userOtherInfoState by viewModel.otherInfoViewModel.otherInfoState.collectAsState()
    val showWmrcListLoading = remember { mutableStateOf(false) }
    val validateForm = remember { mutableStateOf(false) }
    val hasDivisionAccessChanged = remember { mutableStateOf(false) }
    val hasGroupChanged = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {

        snapshotFlow { userOtherInfoState.dialogWmrcGroupState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        showWmrcListLoading.value = true
                    }
                    is DataState.Success -> {
                        showWmrcListLoading.value = false
                    }
                    is DataState.Error -> {
                        showWmrcListLoading.value = false
                    }
                    else -> {}
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth().verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {


        PersonalInformation(
            viewModel.personalInfoViewModel,
            false,
            {}
        )

        LoginInformation(
            viewModel.loginInfoViewModel,
            false,
            userId = viewModel.userId,
            userName = viewModel.oldUsername.value,
            onEmailNewPasswordClick = {
                if (viewModel.isNewPasswordValid()) {
                    viewModel.emailNewPassword()
                } else {
                    Toast.makeText(
                        context,
                        "Username, password, and email are required to send new password.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            {}
        )

        OtherInformation(
            viewModel.otherInfoViewModel,
            isAddingUser = false,
            isUpdatingLoggedInUser = user.userId == (AppState.currentUser.value?.userId ?: -1),
            selectedUserType = loginInfo.userType?.name,
            onSubmit = {}
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
        ) {
            if (PermissionsManager.canViewModule(Module.Users.UserRelocate)) {
                AppOutlinedFilledButton(
                    text = "Relocate",
//                    modifier = Modifier.weight(1f)
                ) {
                    if(userOtherInfoState.dialogCongregationGroupsList.isEmpty()){
                        viewModel.otherInfoViewModel.getCongregationGroupsListForDialog()
                    }
                    showRelocateDialog.value = true
                }
            }
            AppOutlinedFilledButton(
                text = "Go To Incident",
                modifier = Modifier.weight(1f)
            ) {
                onGoToIncident(viewModel.userId, viewModel.personalInfoViewModel.userInfo.fullName)
            }
        }

        if (PermissionsManager.canViewModule(Module.Users.Update)) {
            AppFilledButton(
                text = stringResource(id = R.string.save),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                hasDivisionAccessChanged.value =
                    (viewModel.otherInfoViewModel.otherInfoState.value.divisionAccess?.selected?.size ?: 0) !=
                            viewModel.otherInfoViewModel.otherInfo.divisionAccess.size

                hasGroupChanged.value =
                    viewModel.otherInfoViewModel.otherInfo.wmrcGroup?.groupId != viewModel.oldWmrcGroup?.groupId ||
                    viewModel.otherInfoViewModel.otherInfo.wmrcGroup?.type != viewModel.oldWmrcGroup?.type ||
                            viewModel.otherInfoViewModel.otherInfo.congregationGroup?.groupId != viewModel.oldCongregation?.groupId

                showDivisionAccessDialogue.value = hasDivisionAccessChanged.value
//                showCongregationDialog.value = hasGroupChanged

                if (!hasDivisionAccessChanged.value && !hasGroupChanged.value) {
                    viewModel.updateUser(context)
                }
            }
        }
    }
    RelocateDialog(
        showDialog = showRelocateDialog.value,
        content = {
            LazyColumn {
                item {
                    FormDropdown(
                        userOtherInfoState.dialogCongregationGroupsList,
                        selectedOption = viewModel.otherInfoViewModel.selectedCongregation,
                        onOptionSelected =
                            {
                                viewModel.otherInfoViewModel.selectedCongregation = it
                                viewModel.otherInfoViewModel.selectedWmrcGroup = null
                                viewModel.otherInfoViewModel.getWmrcGroupList(it.groupId ?: 0, true)
                            },
                        getLabel = { it.name ?: "" },
                        label = stringResource(R.string.congregation),
                        isLoading = userOtherInfoState.dialogCongregationGroupsState == DataState.Loading,
                        showClearButton = true,
                        onClearDropDown =
                            {
                                viewModel.otherInfoViewModel.selectedWmrcGroup = null
                                viewModel.otherInfoViewModel.selectedCongregation = null
                                viewModel.otherInfoViewModel.getWmrcGroupList(-1, true)
                            },
                        validator = DropDownValidator(stringResource(R.string.congregation)),
                        isFormSubmit = validateForm.value
                    )
                }

                item {
                    Spacer(Modifier.height(10.dp))
                }

                item {
                    FormDropdown(
                        userOtherInfoState.dialogWmrcGroupsList,
                        selectedOption = viewModel.otherInfoViewModel.selectedWmrcGroup,
                        onOptionSelected = { viewModel.otherInfoViewModel.selectedWmrcGroup = it },
                        getLabel = { it.type ?: "" },
                        label = stringResource(R.string.wmrc_group),
                        isLoading = showWmrcListLoading.value,
                        validator = DropDownValidator(stringResource(R.string.wmrc_group)),
                        isFormSubmit = validateForm.value,
                        isEnabled = /*false userOtherInfoState.dialogWmrcGroupsList.isNotEmpty()*/viewModel.otherInfoViewModel.selectedCongregation != null
                    )
                }

            }
        },
        onDismiss = {
            showRelocateDialog.value = false
            viewModel.otherInfoViewModel.selectedWmrcGroup = null
            viewModel.otherInfoViewModel.selectedCongregation = null
                    },
        onConfirm = {
            validateForm.value = true
            if (viewModel.otherInfoViewModel.selectedCongregation != null && viewModel.otherInfoViewModel.selectedWmrcGroup != null){
                showRelocateDialog.value = false
                viewModel.relocateUser(
                    congregation = viewModel.otherInfoViewModel.selectedCongregation?.groupId,
                    type = viewModel.otherInfoViewModel.selectedWmrcGroup?.type
                )
            }
        }
    )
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
    if (showDivisionAccessDialogue.value) {
        CustomAlertDialog(
            title = stringResource(R.string.are_you_sure),
            message = stringResource(R.string.would_you_like_to_update_wmrc_contacts_of_all_congregation_users),
            actionTitle = stringResource(R.string.yes_update_it),
            cancelTitle = stringResource(R.string.no_cancel),
            actionColor = MaterialTheme.colorScheme.error,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            onDismissRequest = {
                showDivisionAccessDialogue.value = false
                scope.launch {
                    delay(1000)
                    showCongregationDialog.value = hasGroupChanged.value
                }
            },
            onAction = {
                showDivisionAccessDialogue.value = false
                viewModel.updateWmrcContactsOfAllUsers = true
                if (!hasGroupChanged.value){
                    viewModel.updateUser(context)
                } else {
                    scope.launch {
                        delay(1000)
                        showCongregationDialog.value = hasGroupChanged.value
                    }
                }
            },
            onCancel = {
                showDivisionAccessDialogue.value = false
                viewModel.updateWmrcContactsOfAllUsers = false
                if (!hasGroupChanged.value){
                    viewModel.updateUser(context)
                } else {
                    scope.launch {
                        delay(1000)
                        showCongregationDialog.value = hasGroupChanged.value
                    }
                }
            })
    }
    if (showCongregationDialog.value) {
        CustomAlertDialog(
            title = stringResource(R.string.are_you_sure),
            message = stringResource(R.string.would_you_like_to_auto_update_wmrc),
            actionTitle = stringResource(R.string.yes_update_it),
            cancelTitle = stringResource(R.string.no_cancel),
            actionColor = MaterialTheme.colorScheme.error,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            onDismissRequest = {
                showCongregationDialog.value = false
            },
            onAction = {
                showCongregationDialog.value = false
                viewModel.autoUpdateWmrcForThisUser = true
//                if (!showDivisionAccessDialogue.value){
                    viewModel.updateUser(context)
//                }
            },
            onCancel = {
                showCongregationDialog.value = false
                viewModel.autoUpdateWmrcForThisUser = false
//                if (!showDivisionAccessDialogue.value){
                    viewModel.updateUser(context)
//                }
            })
    }
}

sealed class TabInfo(val name: String, @param:DrawableRes val icon: Int) {
    data object AccountInfo : TabInfo(
        name = "Account Info",
        icon = R.drawable.ic_name
    )

    data object MyContacts : TabInfo(
        name = "My Contacts",
        icon = R.drawable.ic_user_contacts
    )

    data object MyDevices : TabInfo(
        name = "My Devices",
        icon = R.drawable.ic_user_devices
    )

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
    data object UserSpecificApp : TabInfo(
        name = "User Specific\nApps",
        icon = R.drawable.drawer_apps
    )

    data object DirectoryLogins : TabInfo(
        name = "Church Directory\nLogins",
        icon = R.drawable.dash_wmrc
    )
}

@Composable
fun TabView(
    tabs: List<TabInfo>,
    selectedIndex: TabInfo,
    onTabSelected: (TabInfo) -> Unit
) {
    CustomElevatedCard {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {
            items(tabs){
                    info ->
                val isSelected = info.name == selectedIndex.name

                SelectableButton(
                    text = info.name,
                    icon = info.icon,
                    selected = isSelected
                ) {
                    onTabSelected(info)
                }
            }
            /*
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
            */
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
                    validator = MinimumCharacterValidator(
                        16,
                        "Please enter at least 16 characters!"
                    ),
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
                            if (MinimumCharacterValidator(16, "").validate(value).isValid) {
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

    }
}

@Composable
fun RelocateDialog(
    showDialog: Boolean,
    content: @Composable () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    actionColor: Color = MaterialTheme.colorScheme.primary,
) {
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = "Relocate",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.W800
                        ),
                        textAlign = TextAlign.Start
                    )

                    IconButton(
                        onDismiss,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_30)))

                content()

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))

                AppFilledButton(
                    modifier = Modifier
                        .height(40.dp)
                        .fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = actionColor
                    ),
                    contentPadding = PaddingValues(horizontal = 5.dp),
                    text = "Save",
                    onClick = {
                        onConfirm()
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        EditUserScreen(
            NavHostController(LocalContext.current),
            onGoToIncident = { id, name -> },
            onEditContactClick = { contactCategory, contact -> })
    }
}