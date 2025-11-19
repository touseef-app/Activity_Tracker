package com.weatec.weatecportalv3.features.congregation_groups.presentation.user_group_details

import android.R.attr.label
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.ContactCategory
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.ColorType
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.features.apps.presentation.app_groups.add_app_group_dialog.AddAppGroupDialog
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.DevicesInfo
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupContact
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupDetailsUsersFilters
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupUser
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.congregation_groups.presentation.user_group_details.user_group_filters.GroupDetailsUsersFiltersScreen
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.presentation.components.ContactInfoCard
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.users.presentation.users_list_screen.UserInfoCard
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UserGroupDetailsScreen(
    viewModel: UserGroupDetailsViewModel = hiltViewModel(),
    navController: NavHostController,
    onBackClick: () -> Unit = {},
    onUpdate: () -> Unit,
    onDelete: (CongregationGroup?) -> Unit,
    onSelectContactClick: () -> Unit,
    onUpdateContactClick: (type: String) -> Unit
) {

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showDeleteDialog = remember { mutableStateOf(false) }
    val titles = listOf(
        stringResource(R.string.contacts_of_wmrc_division),
        stringResource(R.string.users_and_devices),
        stringResource(R.string.group_details),
        stringResource(R.string.group_rules)
    )
    var tabIndex by remember { mutableIntStateOf(0) }

    val detailsState by viewModel.detailsState.collectAsState()

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

    LaunchedEffect(savedStateHandle?.get<Pair<ContactCategory, Contact>?>("selected_contact_result")) {
        val result =
            savedStateHandle?.remove<Pair<ContactCategory, Contact>>("selected_contact_result")
        result?.let { (label, contact) ->
            viewModel.onSelectNewContact(contact)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    if (viewModel.name.value != viewModel.userGroup.value?.name) {
                        onUpdate()
                    }
                }

                is DefaultUiEvent.RecordDeleted -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onDelete(viewModel.userGroup.value)
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}

            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(R.string.group_info),
            onLeftClick = {
                onBackClick()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    if (PermissionsManager.canViewModule(Module.Groups.Delete)) {
                        IconButton(
                            onClick = {
                                showDeleteDialog.value = true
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
//                        Image(
//                            painterResource(R.drawable.ic_trash),
//                            contentDescription = null,
//                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
//                            modifier = Modifier
//                                .clickable(onClick = {
//                                    showDeleteDialog.value = true
//                                }),
//                        )
                    }
                }
            })

        Column(
//            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            viewModel.validationError.value?.let {
                Text(
                    it, style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens))
                )
            }

            if (viewModel.userGroup.value != null) {
                TabRow(
                    selectedTabIndex = tabIndex,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    titles.forEachIndexed { index, title ->
                        Tab(
                            text = { Text(title) },
                            selected = tabIndex == index,
                            onClick = { tabIndex = index })
                    }
                }
                when (tabIndex) {
                    0 -> {
                        when (detailsState.groupContactsState) {
                            DataState.Loading -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) { Loader() }
                            }

                            DataState.Success -> {
                                val contacts = detailsState.groupContactsList
                                if (contacts.isEmpty()) {
                                    EmptyRecordsView()
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(
                                                R.dimen.padding_between_content
                                            )
                                        )
                                    ) {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(
                                                dimensionResource(R.dimen.padding_between_content)
                                            )
                                        ) {

                                            item {}
                                            items(contacts) { item ->
                                                ContactInfoCard(item, onUpdateClick = {
                                                    viewModel.selectedContact.value = it
                                                    onUpdateContactClick(it.type ?: "")
                                                }, onRemoveClick = {
                                                    viewModel.onRemoveContact(it)
                                                })
                                            }
                                            item {}
                                        }
                                        if (PermissionsManager.canViewModule(Module.CongregationDefaults.UpdateGroupContacts)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(
                                                            RoundedCornerShape(
                                                                dimensionResource(R.dimen.padding_8)
                                                            )
                                                        )
                                                        .clickable(onClick = {
                                                            viewModel.selectedContact.value = null
                                                            onSelectContactClick()
                                                        })
                                                ) {
                                                    IconAndTextRow(
                                                        text = "Add Contact",
                                                        icon = painterResource(R.drawable.ic_add),
                                                        modifier = Modifier.padding(horizontal = 4.dp),
                                                    )
                                                }
                                            }
//                                            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_content)))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(
                                                    dimensionResource(R.dimen.padding_horizontal_buttons)
                                                )
                                            ) {
                                                AppOutlinedFilledButton(
                                                    text = stringResource(R.string.cancel),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                ) {
                                                    viewModel.onCancelContactsClick()
                                                }
                                                AppFilledButton(
                                                    text = stringResource(R.string.save),
                                                    modifier = Modifier.weight(1f),
                                                    enabled = detailsState.groupContactsList.toSet() != detailsState.groupContactsListBackup.toSet()
                                                ) {
                                                    viewModel.showContactsSaveDialog.value = true
                                                }
                                            }

                                        }

                                    }
                                }
                            }

                            else -> EmptyRecordsView()
                        }
                    }

                    1 -> {
                        when (detailsState.groupUsersState) {
                            DataState.Loading -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) { Loader() }
                            }

                            DataState.Success -> {

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.padding_between_content)
                                    )
                                ) {
                                    if (PermissionsManager.canViewModule(Module.CongregationDefaults.UpdateWmrcGroup)) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(
                                                dimensionResource(R.dimen.padding_between_form_components)
                                            )
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(
                                                    dimensionResource(R.dimen.padding_between_form_components)
                                                )
                                            ) {
                                                FormDropdown<CongregationGroup>(
                                                    modifier = Modifier.weight(1f),
                                                    options = detailsState.groupsList,
                                                    selectedOption = viewModel.selectedCongregation.value,
                                                    onOptionSelected = {
                                                        viewModel.selectedCongregation.value =
                                                            it
                                                        viewModel.getWmrcGroupsForSelectedCongregation()
                                                    },
                                                    getLabel = { it.name ?: "" },
                                                    placeholder = "Select...",
                                                    label = "Congregation",
                                                    isLoading = detailsState.groupsState == DataState.Loading,
                                                    validator = null,
                                                )
                                                FormDropdown<WmrcGroupData>(
                                                    modifier = Modifier.weight(1f),
                                                    options = detailsState.wmrcGroupsList,
                                                    selectedOption = viewModel.selectedWMRCGroup.value,
                                                    onOptionSelected = {
                                                        viewModel.selectedWMRCGroup.value = it
                                                    },
                                                    getLabel = { it.type ?: "" },
                                                    placeholder = "Select...",
                                                    label = "WMRC Group",
                                                    isLoading = detailsState.groupsState == DataState.Loading,
                                                    validator = DropDownValidator("WMRC Group"),
                                                    isFormSubmit = viewModel.validateForm.value,
                                                    showClearButton = viewModel.selectedWMRCGroup.value != null,
                                                    onClearDropDown = {
                                                        viewModel.selectedWMRCGroup.value = null
                                                    }
                                                )
                                            }

                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(
                                                    dimensionResource(R.dimen.padding_between_form_components)
                                                )
                                            ) {
                                                Text(
                                                    "Update Contacts",
                                                    style = TextStyle(
                                                        color = LocalColors.current.dialogColor,
                                                        fontFamily = primaryFontFamily,
                                                        fontWeight = FontWeight.Normal,
                                                        fontSize = 11.sp
                                                    ),
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    val labelStyle = TextStyle(
                                                        fontWeight = FontWeight.Normal,
                                                        color = LocalColors.current.dialogColor
                                                    )
                                                    AppCheckbox(
                                                        checked = viewModel.isHomeDeaconChecked.value,
                                                        onCheckedChange = {
                                                            viewModel.isHomeDeaconChecked.value =
                                                                !viewModel.isHomeDeaconChecked.value
                                                        },
                                                        label = "Home Deacon",
                                                        labelStyle = labelStyle,
                                                    )
                                                    AppCheckbox(
                                                        checked = viewModel.isWeatecDeaconChecked.value,
                                                        onCheckedChange = {
                                                            viewModel.isWeatecDeaconChecked.value =
                                                                !viewModel.isWeatecDeaconChecked.value
                                                        },
                                                        label = "Weatec Deacon",
                                                        labelStyle = labelStyle,
                                                    )
                                                    AppCheckbox(
                                                        checked = viewModel.isWMRCContactChecked.value,
                                                        onCheckedChange = {
                                                            viewModel.isWMRCContactChecked.value =
                                                                !viewModel.isWMRCContactChecked.value
                                                        },
                                                        label = "WMRC Contact",
                                                        labelStyle = labelStyle,
                                                    )
                                                }
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(
                                                    dimensionResource(R.dimen.padding_between_form_components)
                                                ),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                AppFilledButton(
                                                    text = stringResource(R.string.update),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    viewModel.onUpdateUsersClick()
                                                }
                                                val badge =
                                                    viewModel.userFilters.value.appliedFiltersCount()
                                                BadgedBox(
                                                    badge = {
                                                        if (badge > 0) {
                                                            Badge(
                                                                containerColor = Color.Red,
                                                                contentColor = Color.White
                                                            ) {
                                                                Text("$badge")
                                                            }
                                                        }
                                                    }) {
                                                    IconButton(
                                                        {
                                                            viewModel.showUserFiltersDialog.value =
                                                                true
                                                        }, modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Icon(
                                                            painterResource(R.drawable.ic_filter),
                                                            contentDescription = null
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    val users = detailsState.groupUsersList
                                    if (users.isEmpty()) {
                                        EmptyRecordsView()
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(
                                                dimensionResource(
                                                    R.dimen.padding_between_content
                                                )
                                            )
                                        ) {

                                            item {}
                                            items(users) { item ->
                                                UserInfoCard(
                                                    item,
                                                    viewModel.userGroup.value?.name ?: "",
                                                    isSelected = (item in viewModel.selectedUsers),
                                                    onCheck = {
                                                        if (item in viewModel.selectedUsers) {
                                                            viewModel.selectedUsers.remove(item)
                                                        } else {
                                                            viewModel.selectedUsers.add(item)
                                                        }
                                                    },
                                                    viewModel.wmrcGroupsList,
                                                    {
                                                        viewModel.onGroupSelection(item, it)
                                                    }
                                                )
                                            }
                                            item {}
                                        }
                                    }
                                }
                            }

                            else -> EmptyRecordsView()
                        }
                    }

                    2 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = dimensionResource(R.dimen.padding_screens))
                                .padding(top = dimensionResource(R.dimen.padding_between_content)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                        ) {

                            FormTextField(
                                modifier = Modifier,
                                value = viewModel.name.value ?: "",
                                onValueChange = {
                                    viewModel.name.value = it
                                },
                                label = stringResource(R.string.group_name) + "*",
                                validator = NotEmptyValidator("Title"),
                                isFormSubmit = viewModel.validateForm.value,
                            )

                            if (PermissionsManager.canViewModule(Module.Groups.Update)) {
                                AppFilledButton(
                                    text = stringResource(id = R.string.save),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    viewModel.validateForm.value = true
                                    viewModel.onSave()
                                    focusManager.clearFocus()
                                }
                            }
                        }
                    }

//                    2 -> {
//                        if (detailsState.usersState == DataState.Idle) {
//                            LaunchedEffect(Unit) {
//                                viewModel.getUsers()
//                            }
//                        } else if (detailsState.usersState == DataState.Loading) {
//                            Box(
//                                modifier = Modifier.fillMaxSize(),
//                                contentAlignment = Alignment.Center
//                            ) {
//                                Loader()
//                            }
//                        } else if (detailsState.users.isEmpty()) {
//                            NoContentView("No Users Found", null)
//                        } else {
//                            LazyColumn(
//                                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
//                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
//                            ) {
//                                item {}
//
//                                items(detailsState.users) { item ->
//                                    UserCard(
//                                        groupUser = item,
//                                    )
//                                }
//
//                                item {}
//                            }
//                        }
//                    }

                    3 -> {
                        if (detailsState.rulesState == DataState.Idle) {
                            LaunchedEffect(Unit) {
                                viewModel.getRules()
                            }
                        } else if (detailsState.rulesState == DataState.Loading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader()
                            }
                        } else if (detailsState.rules.isEmpty()) {
                            NoContentView("No Rules Found", null)
                        } else {
                            LazyColumn(
                                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                            ) {
                                item {}

                                items(detailsState.rules) { item ->
                                    RuleCard(
                                        info = item,
                                    )
                                }

                                item {}
                            }
                        }
                    }


                    else -> EmptyRecordsView()

                }

            }
        }

        if (viewModel.showLoader.value) {
            ProgressDialog()
        }

        if (showDeleteDialog.value) {
            CustomAlertDialog(
                title = "Are you sure?",
                message = "You won't be able to revert this!",
                actionTitle = "Delete",
                cancelTitle = "Cancel",
                actionColor = MaterialTheme.colorScheme.error,
                onAction = {
                    showDeleteDialog.value = false
                    viewModel.deleteGroup()
                },
                onCancel = {
                    showDeleteDialog.value = false
                })
        }

        if (viewModel.showEmptyTypeDialog.value) {
            CustomAlertDialog(
                title = "Missing Field",
                message = "WMRC Group is a required field for all users. Please select a type before saving.",
                actionTitle = "Ok",
                cancelTitle = null,
                onAction = {
                    viewModel.showEmptyTypeDialog.value = false
                })
        }

        if (viewModel.showContactsSaveDialog.value) {
            CustomAlertDialog(
                title = "Are you sure?",
                message = "Would you like to update WMRC/Deacon contacts for all users?",
                actionTitle = "Yes",
                cancelTitle = "No",
                onAction = {
                    viewModel.showContactsSaveDialog.value = false
                    viewModel.onSaveContactsClick(true)
                },
                onCancel = {
                    viewModel.showContactsSaveDialog.value = false
                    viewModel.onSaveContactsClick(false)
                },
                onDismissRequest = {
                    viewModel.showContactsSaveDialog.value = false
                })
        }

        if (viewModel.showUsersSaveDialog.value) {
            CustomAlertDialog(
                title = "Are you sure?",
                message = "This will update all selected users",
                actionTitle = "Yes",
                cancelTitle = "No, Cancel",
                onAction = {
                    viewModel.showUsersSaveDialog.value = false
                    viewModel.onSaveUsersClick()
                },
                onCancel = {
                    viewModel.showUsersSaveDialog.value = false
//                    viewModel.onSaveUsersClick(false)
                },
                onDismissRequest = {
                    viewModel.showUsersSaveDialog.value = false
                })
        }

        AnimatedVisibility(
            visible = viewModel.showUserFiltersDialog.value, enter = fadeIn(), exit = fadeOut()
        ) {
            GroupDetailsUsersFiltersScreen(
                filters = viewModel.userFilters.value,
                wmrcGroups = detailsState.wmrcGroupsList,
                onActionClick = {
                    viewModel.filterUsers(it)
                    viewModel.showUserFiltersDialog.value = false
                },
                onResetFiltersClick = {
                    viewModel.filterUsers(GroupDetailsUsersFilters())
                    viewModel.showUserFiltersDialog.value = false
                },
                onCloseClick = {
                    viewModel.showUserFiltersDialog.value = false
                }
            )
        }
    }
}

@Composable
fun RuleCard(info: Rule) {
    CustomElevatedCard() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                info.refRuleTypeCd?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.rule_type),
                        text = it,
                    )
                }
                info.adjustTypeCd?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.points_type),
                        text = it,
                    )
                }
                info.valueTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.url_keyword),
                        text = it,
                    )
                }
                info.pointsAdjustNr?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.points),
                        text = it,
                    )
                }
                info.user?.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.user_name),
                        text = it,
                    )
                }
                info.device?.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.device_name),
                        text = it,
                    )
                }
                info.finalYn?.let {
                    HeadingWithText(
                        modifier = Modifier,
                        headingText = stringResource(R.string.final_),
                        text = it,
                    )
                }
            }
        }
    }
}

//@Composable
//private fun UserCard(groupUser: GroupUser) {
//
//    var expanded by remember { mutableStateOf(false) }
//    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown
//
//    val backgroundColor = MaterialTheme.colorScheme.secondaryContainer.toArgb()
//    val elevation = 1.dp
//    val shadowColor = Color.Black.copy(alpha = 0.2f)
//    val pxElevation = with(LocalDensity.current) { elevation.toPx() }
//
//    val titles = listOf("Devices for User")
//    var tabIndex by remember { mutableIntStateOf(0) }
//
//    Column(
//        modifier = Modifier.drawBehind {
//            if (expanded) {
//                val cornerRadius = 12.dp.toPx()
//                val paint = Paint().asFrameworkPaint().apply {
//                    isAntiAlias = true
//                    color = backgroundColor
//                    setShadowLayer(pxElevation, 0f, pxElevation / 2, shadowColor.toArgb())
//                }
//                this.drawContext.canvas.nativeCanvas.apply {
//                    save()
//                    drawRoundRect(
//                        0f, 0f, size.width, size.height, cornerRadius, cornerRadius, paint
//                    )
//                    restore()
//                }
//            }
//        }) {
//        CustomElevatedCard(
//            modifier = Modifier,
//            onClick = {
//                expanded = !expanded
//            }
//        ) {
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(dimensionResource(R.dimen.padding_cards_content)),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Column(
//                    modifier = Modifier.weight(1f),
//                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
//                ) {
//                    FlowRow(
//                        maxItemsInEachRow = 2,
//                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
//                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
//                    ) {
//                        groupUser.username?.let {
//                            HeadingWithText(
//                                modifier = Modifier.weight(1f),
//                                headingText = stringResource(R.string.user_name),
//                                text = it,
//                            )
//                        }
//                        groupUser.fullName?.let {
//                            HeadingWithText(
//                                modifier = Modifier.weight(1f),
//                                headingText = stringResource(R.string.full_name),
//                                text = it,
//                            )
//                        }
//                        groupUser.role?.name?.let {
//                            HeadingWithText(
//                                modifier = Modifier.weight(1f),
//                                headingText = stringResource(R.string.user_type),
//                                text = it,
//                            )
//                        }
//                        groupUser.companyName?.takeIf { it.isNotEmpty() }?.let { it ->
//                            HeadingWithText(
//                                modifier = Modifier.weight(1f),
//                                headingText = stringResource(R.string.company_name),
//                                text = it,
//                            )
//                        }
//                    }
//                }
//                IconButton(
//                    onClick = {
//                        expanded = !expanded
//                    }, modifier = Modifier.width(30.dp)
//                ) {
//                    Icon(
//                        icon,
//                        contentDescription = null,
//                        tint = LocalColors.current.textFieldHint
//                    )
//                }
//            }
//        }
//        AnimatedVisibility(
//            visible = expanded,
//        ) {
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth(),
//            ) {
//                TabRow(
//                    selectedTabIndex = tabIndex,
//                    containerColor = Color.Transparent,
//                    contentColor = LocalColors.current.textFieldHint
//                ) {
//                    titles.forEachIndexed { index, title ->
//                        Tab(
//                            text = { Text(title) },
//                            selected = tabIndex == index,
//                            onClick = { tabIndex = index })
//                    }
//                }
//                if (groupUser.devices?.isNotEmpty() == true) {
//                    groupUser.devices.forEachIndexed { index, item ->
//                        DeviceCard(item)
//                        if (index < groupUser.devices.lastIndex) {
//                            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
//                        }
//                    }
//                } else {
//                    NoContentView("No Devices Found", null)
//                }
//            }
//        }
//    }
//}

@Composable
private fun DeviceCard(device: DevicesInfo) {
    CustomElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        addShadow = false,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                device.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.name),
                        text = it,
                    )
                }
                device.deviceTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.device_id),
                        text = it,
                    )
                }
                device.platform?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.platform),
                        text = it,
                    )
                }
                device.subscription?.subscriptionTx?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.subscription),
                        text = it,
                    )
                }
                device.onlineYN?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.online),
                        text = it,
                    )
                }
                device.deviceType?.name?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.type),
                        text = it,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactInfoCard(
    groupContact: GroupContact,
    onUpdateClick: (GroupContact) -> Unit,
    onRemoveClick: (GroupContact) -> Unit,
) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {

            groupContact.contactId?.let {
                IconAndTextRow(
                    text = groupContact.contact?.name ?: "",
                    icon = painterResource(R.drawable.ic_name),
                    rightView = {
                        IconAndTextRow(
                            modifier = Modifier,
                            text = "${groupContact.contactId}",
                            icon = painterResource(R.drawable.comment_id),
                        )
                    },
                    border = SideBorder.BOTTOM
                )
            }

            groupContact.type?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_contact_type),
                )
            }
            groupContact.contact?.email?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_email),
                )
            }
            groupContact.contact?.phone?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_phone),
                )
            }
            groupContact.contact?.cell?.let {
                IconAndTextRow(
                    text = it,
                    icon = painterResource(R.drawable.ic_call),
                )
            }
            if (PermissionsManager.canViewModule(Module.CongregationDefaults.UpdateGroupContacts)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .drawBorder(SideBorder.TOP, LocalColors.current.horizontalDivider),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    AppOutlinedFilledButton(
                        modifier = Modifier.height(25.dp),
                        textModifier = Modifier.padding(horizontal = 5.dp),
                        text = "Update",
                        contentPadding = PaddingValues(0.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = ColorType.Green.fill,
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ColorType.Green.fill
                        ),
                        textStyle = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 12.sp,
                            color = ColorType.Green.text
                        )
                    ) {
                        onUpdateClick(groupContact)
                    }
                    if (groupContact.type?.contains("WMRC") == true) {
                        AppOutlinedFilledButton(
                            modifier = Modifier.height(25.dp),
                            textModifier = Modifier.padding(horizontal = 5.dp),
                            text = "Remove",
                            contentPadding = PaddingValues(0.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (groupContact.contactId != null) ColorType.Orange.fill else MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.3f
                                ),
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ColorType.Orange.fill
                            ),
                            textStyle = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 12.sp,
                                color = if (groupContact.contactId != null) ColorType.Orange.text else MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.3f
                                )
                            ),
                            enabled = groupContact.contactId != null
                        ) {
                            onRemoveClick(groupContact)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserInfoCard(
    groupUser: GroupUser,
    groupName: String,
    isSelected: Boolean,
    onCheck: (Boolean) -> Unit,
    wmrcGroups: List<String>,
    onGroupSelection: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        AppCheckbox(isSelected, onCheckedChange = onCheck)

        CustomElevatedCard(
            onClick = {
                onCheck(!isSelected)
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 2.dp,
                        horizontal = dimensionResource(R.dimen.padding_cards_content)
                    ),
            ) {

                IconAndTextRow(
                    text = groupUser.username ?: "",
                    icon = painterResource(R.drawable.ic_name),
                    border = SideBorder.BOTTOM,
                    rightView = {
                        IconAndTextRow(
                            modifier = Modifier,
                            text = "${groupUser.userId}",
                            icon = painterResource(R.drawable.comment_id),
                        )
                    },
                )

                IconAndTextRow(
                    text = groupName,
                    icon = painterResource(R.drawable.ic_congregation),
                )
                groupUser.companyName?.let {
                    IconAndTextRow(
                        text = it,
                        icon = painterResource(R.drawable.ic_company),
                    )
                }
                groupUser.email?.let {
                    IconAndTextRow(
                        text = it,
                        icon = painterResource(R.drawable.ic_email),
                    )
                }
                groupUser.phone?.let {
                    IconAndTextRow(
                        text = it,
                        icon = painterResource(R.drawable.ic_phone),
                    )
                }

                IconAndTextRow(
                    text = "Online Devices (${groupUser.devices?.firstOrNull()?.onlineDevices ?: 0})",
                    icon = painterResource(R.drawable.ic_user_devices),
                    rightView = {
                        Text(
                            "Offline Devices (${groupUser.devices?.firstOrNull()?.offlineDevices ?: 0})",
                            style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            ),
                        )
                    },
                    border = SideBorder.BOTTOM,
                )

                FormTextField(
                    modifier = Modifier.padding(vertical = 8.dp),
                    label = "WMRC Group",
                    value = groupUser.linkedGroups?.firstOrNull()?.groupContactWmrc?.selectedType
                        ?: "",
                    onValueChange = {},
                    isEnabled = false
                )

//            FormDropdown<String>(
//                options = wmrcGroups,
//                selectedOption = groupUser.linkedGroups?.firstOrNull()?.groupContactWmrc?.selectedType,
//                onOptionSelected = { onGroupSelection(it) },
//                getLabel = { it },
//                placeholder = "Select...",
//                label = "WMRC Group",
//                modifier = Modifier.padding(vertical = 8.dp)
//            )
            }
        }
    }
}