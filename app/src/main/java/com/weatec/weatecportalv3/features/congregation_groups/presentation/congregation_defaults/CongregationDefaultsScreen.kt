package com.weatec.weatecportalv3.features.congregation_groups.presentation.congregation_defaults

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.ColorType
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupContact
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupUser
import com.weatec.weatecportalv3.features.congregation_groups.presentation.add_group_dialog.AddGroupDialog
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CongregationDefaultsScreen(
    navController: NavHostController,
    viewModel: CongregationDefaultsViewModel = hiltViewModel(),
    onSelectContactClick: () -> Unit,
    onUpdateContactClick: (type: String) -> Unit
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val dataState by viewModel.dataState.collectAsState()

    val titles = listOf(
        stringResource(R.string.contacts_of_wmrc_division),
        stringResource(R.string.users_of_wmrc_division)
    )
    var tabIndex by remember { mutableIntStateOf(0) }

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

    LaunchedEffect(savedStateHandle?.get<Pair<ContactCategory, Contact>?>("selected_contact_result")) {
        val result =
            savedStateHandle?.remove<Pair<ContactCategory, Contact>>("selected_contact_result")
        result?.let { (label, contact) ->
            viewModel.onSelectNewContact(contact)
        }
    }

//    LaunchedEffect(savedStateHandle.get<Pair<ContactCategory, Contact>?>("updated_contact_result")) {
//        val result = savedStateHandle.remove<Pair<ContactCategory, Contact>>("updated_contact_result")
//        result?.let { (label, contact) ->
//            Log.d("MainClass","updated contact -> ${contact.name}")
////            viewModel.userContactsViewModel.setContactForCategory(label, contact)
//        }
//    }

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
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.congregation_defaults
            ), leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                drawerController.open()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    if (PermissionsManager.canViewModule(Module.Groups.Create)) {
                        IconButton(
                            {
                                viewModel.showAddDialog.value = true
                            }, modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            })

        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            FormDropdown<CongregationGroup>(
                options = dataState.groupsList,
                selectedOption = viewModel.selectedGroup.value,
                onOptionSelected = {
                    viewModel.selectedGroup.value = it
                    viewModel.getGroupContacts()
                },
                getLabel = { it.name ?: "" },
                placeholder = "Select...",
                label = "WMRC DIVISIONS*",
                isLoading = dataState.groupsState == DataState.Loading,
                validator = null,
            )

            viewModel.validationError.value?.let {
                Text(it, style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.error
                ))
            }

            if (viewModel.selectedGroup.value != null) {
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
                        when (dataState.groupContactsState) {
                            DataState.Loading -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) { Loader() }
                            }

                            DataState.Success -> {
                                val contacts = dataState.groupContactsList
                                if (contacts.isEmpty()) {
                                    EmptyRecordsView()
                                } else {
                                    Column {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(
                                                dimensionResource(
                                                    R.dimen.padding_between_content
                                                )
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
                                            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_content)))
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
                                                    enabled = dataState.groupContactsList.firstOrNull { it.groupId == null && it.contactId == null } == null
                                                ) {
                                                    viewModel.showContactsSaveDialog.value =
                                                        true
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
                        when (dataState.groupUsersState) {
                            DataState.Loading -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) { Loader() }
                            }

                            DataState.Success -> {
                                val users = dataState.groupUsersList
                                if (users.isEmpty()) {
                                    EmptyRecordsView()
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))) {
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
                                                    viewModel.selectedGroup.value?.name ?: "",
                                                    viewModel.wmrcGroupsList,
                                                    {
                                                        viewModel.onGroupSelection(item, it)
                                                    }
                                                )
                                            }
                                            item {}
                                        }
                                        if (PermissionsManager.canViewModule(Module.CongregationDefaults.UpdateWmrcGroup)) {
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
                                                    viewModel.onCancelUsersClick()
                                                }
                                                AppFilledButton(
                                                    text = stringResource(R.string.save),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    viewModel.validateUsersListType()
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            else -> EmptyRecordsView()
                        }
                    }
                }
            }
        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }

    AnimatedVisibility(
        visible = viewModel.showAddDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        AddGroupDialog(onBackClick = {
            viewModel.showAddDialog.value = false
        }, onCreate = {
            viewModel.showAddDialog.value = false
            viewModel.getGroups()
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

    if (viewModel.showUsersSaveDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "Would you like to change WMRC Group",
            actionTitle = "Yes",
            cancelTitle = "No",
            onAction = {
                viewModel.showUsersSaveDialog.value = false
                viewModel.onSaveUsersClick(true)
            },
            onCancel = {
                viewModel.showUsersSaveDialog.value = false
                viewModel.onSaveUsersClick(false)
            },
            onDismissRequest = {
                viewModel.showUsersSaveDialog.value = false
            })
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
                                color = ColorType.Orange.fill,
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ColorType.Orange.fill
                            ),
                            textStyle = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 12.sp,
                                color = if (groupContact.contactId != null) ColorType.Orange.text else ColorType.Orange.text.copy(
                                    alpha = 0.6f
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
    wmrcGroups: List<String>,
    onGroupSelection: (String) -> Unit
) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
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

            FormDropdown<String>(
                options = wmrcGroups,
                selectedOption = groupUser.linkedGroups?.firstOrNull()?.groupContactWmrc?.selectedType,
                onOptionSelected = { onGroupSelection(it) },
                getLabel = { it },
                placeholder = "Select...",
                label = "WMRC Group",
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}