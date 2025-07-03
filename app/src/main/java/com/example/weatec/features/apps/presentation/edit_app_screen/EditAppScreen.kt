package com.example.weatec.features.apps.presentation.edit_app_screen

import android.R.attr.enabled
import android.R.attr.visible
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.AppRadioButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormDropdownWithSections
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.MultiSelectDropDown
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NextButton
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.presentation.app_groups.add_app_group_dialog.AddAppGroupDialog
import com.example.weatec.features.apps.presentation.components.AppInfoCard
import com.example.weatec.features.usage_record.presentation.components.UsageRecordCard
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditAppScreen(
    viewModel: EditAppViewModel,
    commonDataViewModel: CommonDataViewModel,
    onBackClick: () -> Unit,
    onAppDelete: (App) -> Unit,
    onAppUpdate: () -> Unit
) {

    val dataState by viewModel.dataState.collectAsState()
    val commonDataState by commonDataViewModel.dataState.collectAsState()
    val isShowingUserAppList by viewModel.isShowingUserAppList.collectAsState()
    val context = LocalContext.current
    var showLoader by remember { mutableStateOf(true) }
    var showAddDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }
    val showUngroupDialog = remember { mutableStateOf(false) }

    LaunchedEffect(commonDataState) {
        viewModel.updateDataSelection(commonDataState)
    }

    LaunchedEffect(dataState.appInfo) {
        if (dataState.appInfo.id != null) {
            viewModel.updateDataSelection(commonDataState)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> showLoader = true

                is DefaultUiEvent.Success -> {
                    showLoader = false
                }

                is DefaultUiEvent.Error -> {
                    showLoader = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    showLoader = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onAppUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onAppDelete(viewModel.dataState.value.appInfo)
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
                id = if (viewModel.isNewApp) R.string.categorize_new_app else R.string.edit_app_list
            ), leftIcon = painterResource(R.drawable.ic_back), onLeftClick = {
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
                    if (!isShowingUserAppList && PermissionsManager.canViewModule(Module.Apps.AssignUserApp)) {
                        IconButton(
                            onClick = {
                                commonDataViewModel.getUsersForFilters()
                                viewModel.onAssignToUserClick()
                            },
                            modifier = Modifier.size(25.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_user_add),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (PermissionsManager.canViewModule(Module.Apps.Delete)) {
                        Image(
                            painterResource(R.drawable.ic_trash),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .clickable(onClick = {
                                    showDeleteDialog.value = true
                                }),
                        )
                    }
                }

            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }

            item {
                AppInfoCard(
                    dataState.appInfo,
                    viewModel,
                    commonDataViewModel
                )
            }

            item {
                AppImageCard()
            }

            item {
                UsageCountInfoCard(viewModel)
            }

            item {
                CategorizationInfoCard(
                    viewModel,
                    commonDataState.guidelinesCategoriesList,
                    commonDataState.categoryLevelsList,
                    commonDataState.appTypesList
                )
            }

            if (!isShowingUserAppList) {
                item {
                    SameCategoryApps(
                        viewModel, commonDataState.appGroupsList,
                        onAddClick = {
                            showAddDialog.value = true
                        })
                }
            }

            item {
                ReviewerNotes(viewModel)
            }

            if (!viewModel.isNewApp && !isShowingUserAppList) {
                item {
                    UsageRecords(viewModel)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
                    if (!viewModel.isNewApp) {
                        AppOutlinedFilledButton(
                            text = "Ungroup",
                            modifier = Modifier
                                .weight(1f)
                        ) {
                            showUngroupDialog.value = true
                        }
                    }
                    if (PermissionsManager.canViewModule(Module.Apps.Update)) {
                        AppFilledButton(
                            modifier = Modifier.weight(1f), text = stringResource(R.string.save)
                        ) {
                            viewModel.save()
                        }
                    }
                }
            }

            if (viewModel.isNewApp) {
                item {
                    NextButton("Next New App") {
                        viewModel.skipNewApp()
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }
        }
    }

    AnimatedVisibility(
        visible = showAddDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        AddAppGroupDialog(onBackClick = {
            showAddDialog.value = false
        }, onCreate = {
            commonDataViewModel.getAppGroupsList()
            showAddDialog.value = false
        })
    }

    if (showLoader) {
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
                viewModel.deleteApp()
            },
            onCancel = {
                showDeleteDialog.value = false
            }
        )
    }

    if (showUngroupDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Yes, Ungroup",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showUngroupDialog.value = false
                viewModel.ungroup()
            },
            onCancel = {
                showUngroupDialog.value = false
            }
        )
    }

}

@Composable
private fun AppInfoCard(
    info: App,
    viewModel: EditAppViewModel,
    commonDataViewModel: CommonDataViewModel,
) {
    val dataState by commonDataViewModel.dataState.collectAsState()
    val isShowingUserAppList by viewModel.isShowingUserAppList.collectAsState()

    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormTextField(
                info.appName ?: "",
                { },
                label = stringResource(R.string.app_name_field_title) + ":",
                isEnabled = false
            )

            FormTextField(
                info.appTitle ?: "",
                { },
                label = stringResource(R.string.app_title) + ":",
                isEnabled = false
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    info.appPlatform ?: "",
                    { },
                    label = stringResource(R.string.app_platform) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    if (info.firstSeenDate != null) formatDateString(
                        info.firstSeenDate, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "",
                    { },
                    label = stringResource(R.string.first_seen_date) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    if (info.modifiedDate != null) formatDateString(
                        info.modifiedDate, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "",
                    { },
                    label = stringResource(R.string.date_modified) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    info.appPackageName ?: "",
                    { },
                    label = stringResource(R.string.app_id_playstore_listing) + ":",
                    isEnabled = false,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isShowingUserAppList) {
                FormDropdown<User?>(
                    modifier = Modifier,
                    options = dataState.usersList,
                    selectedOption = viewModel.selectedUser.value,
                    onOptionSelected = { viewModel.selectedUser.value = it },
                    getLabel = { state -> state?.name ?: "" },
                    label = stringResource(R.string.user_name) + "*",
                    placeholder = "Select...",
                    showClearButton = viewModel.selectedUser.value != null,
                    onClearDropDown = { viewModel.selectedUser.value = null },
                    validator = null,
                )
            }

            MultiSelectDropDown<InstallerSource>(
                minHeight = 40.dp,
                options = viewModel.tempInstallerSourcesList,
                selectedOptions = viewModel.selectedInstallerSources,
                onOptionSelected = { selectedItem ->
                    viewModel.selectedInstallerSources.add(selectedItem)
                    viewModel.updateTempInstallerSourcesList()
                },
                onOptionRemoved = { removedItem ->
                    viewModel.selectedInstallerSources.remove(removedItem)
                    viewModel.updateTempInstallerSourcesList()
                },
                modifier = Modifier.fillMaxWidth(),
                getLabel = { it.packageName ?: "" },
                label = "Enable/Disable Installer Source For App",
                placeholder = "Select",
                validator = null,
            )
        }
    }
}

@Composable
private fun AppImageCard() {

    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Box(
                Modifier.fillMaxSize()
//                    .aspectRatio(2f)
            ) {
                NoContentView(
                    "Sorry Cannot Load Page Image",
                    painterResource(R.drawable.tab_incident),
                    textStyle = TextStyle(
                        fontSize = 14.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun UsageCountInfoCard(viewModel: EditAppViewModel) {

    val dataState by viewModel.dataState.collectAsState()

    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    Text(
                        stringResource(R.string.last_month_usage_count),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Row {
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.phones),
                            text = "${dataState.phoneEventsCount}",
                        )
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.other_devices),
                            text = "${dataState.otherDeviceEventsCount}",
                        )
                    }
                }
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.last_modified_date),
                    text = if (dataState.appInfo.modifiedDate != null) formatDateString(
                        input = dataState.appInfo.modifiedDate!!,
                        inputFormat = "yyyy-MM-dd'T'HH:mm:ss",
                        outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "",
                )
            }
        }
    }
}

@Composable
private fun CategorizationInfoCard(
    viewModel: EditAppViewModel,
    groupedAppGuidelineCategories: Map<String, List<AppGuidelineCategory>>,
    appCategoryLevelsList: List<AppCategoryLevel>,
    appTypesList: List<AppType>
) {

    CustomElevatedCard(

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                if (viewModel.otherDevicesState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.other_devices),
                        deviceState = viewModel.otherDevicesState.value,
                        onDeviceStateChange = {
                            viewModel.updateOtherDeviceState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        appCategoryLevelsList = appCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = true
                    )
                }
                VerticalDivider(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.padding_between_form_components)),
                    color = MaterialTheme.colorScheme.primary,
                    thickness = 0.5.dp
                )
                if (viewModel.phonesState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.phones),
                        deviceState = viewModel.phonesState.value,
                        onDeviceStateChange = {
                            viewModel.updatePhoneState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        appCategoryLevelsList = appCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = viewModel.enablePhonesTraffic.value,
                        checked = viewModel.enablePhonesTraffic.value,
                        checkboxLabel = "Phones Traffic",
                        onCheckedChange = {
                            viewModel.enableDisablePhonesTraffic(it)
                        }
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.primary,
                thickness = 0.5.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                if (viewModel.otherMDMState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.other_mdm),
                        deviceState = viewModel.otherMDMState.value,
                        onDeviceStateChange = {
                            viewModel.updateOtherMDMState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        appCategoryLevelsList = appCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = viewModel.enableOtherMDMTraffic.value,
                        checked = viewModel.enableOtherMDMTraffic.value,
                        checkboxLabel = "Other MDM Traffic",
                        onCheckedChange = {
                            viewModel.enableDisableOtherMDMTraffic(it)
                        }
                    )
                }
                VerticalDivider(
                    modifier = Modifier
                        .padding(horizontal = 10.dp),
                    color = MaterialTheme.colorScheme.primary,
                    thickness = 0.5.dp
                )
                if (viewModel.phonesMDMState.value != null) {
                    DeviceCategorizationInfo(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = dimensionResource(R.dimen.padding_between_form_components)),
                        title = stringResource(R.string.phones_mdm),
                        deviceState = viewModel.phonesMDMState.value,
                        onDeviceStateChange = {
                            viewModel.updatePhonesMDMState(it)
                        },
                        groupedAppGuidelineCategories = groupedAppGuidelineCategories,
                        appCategoryLevelsList = appCategoryLevelsList,
                        appTypesList = appTypesList,
                        enabled = viewModel.enablePhonesMDMTraffic.value,
                        checked = viewModel.enablePhonesMDMTraffic.value,
                        checkboxLabel = "Phones MDM Traffic",
                        onCheckedChange = {
                            viewModel.enableDisablePhonesMDMTraffic(it)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceCategorizationInfo(
    modifier: Modifier,
    title: String,
    deviceState: DeviceState?,
    onDeviceStateChange: (DeviceState?) -> Unit,
    groupedAppGuidelineCategories: Map<String, List<AppGuidelineCategory>>,
    appCategoryLevelsList: List<AppCategoryLevel>,
    appTypesList: List<AppType>,
    enabled: Boolean = false,
    checked: Boolean? = null,
    checkboxLabel: String = "",
    onCheckedChange: ((Boolean) -> Unit)? = null
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(25.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title, style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(end = 4.dp)
            )
            if (checked != null) {
                AppCheckbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    label = checkboxLabel,
                    labelStyle = TextStyle(
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    size = 15.dp,
                )
            }
        }

        FormDropdownWithSections<AppGuidelineCategory>(
            options = groupedAppGuidelineCategories,
            selectedOption = deviceState?.selectedGuideline,
            onOptionSelected = {
                onDeviceStateChange(deviceState?.copy(selectedGuideline = it))
            },
            getLabel = { state -> state.name ?: "" },
            placeholder = "Select...",
            validator = null,
            isEnabled = enabled
        )

        val selected = deviceState?.selectedAppType

        val private = appTypesList.firstOrNull { it.appTypeId == 1 }
        if (private != null) {
            AppRadioButton(
                checked = private.appTypeId == selected?.appTypeId,
                onCheckedChange = {
                    onDeviceStateChange(deviceState?.copy(selectedAppType = private))
                },
                label = private.name ?: "Private",
                isEnabled = enabled
            )
        }

        val privateUnless = appTypesList.firstOrNull { it.appTypeId == 4 }
        if (privateUnless != null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                AppRadioButton(
                    checked = privateUnless.appTypeId == selected?.appTypeId,
                    onCheckedChange = {
                        onDeviceStateChange(deviceState?.copy(selectedAppType = privateUnless))
                    },
                    label = privateUnless.name ?: "Private Unless",
                    isEnabled = enabled
                )

                FormTextField(
                    value = deviceState?.manualScore ?: "",
                    onValueChange = {
                        val filtered = it.filterIndexed { index, c ->
                            c.isDigit() ||
                                    (c == '.' && !it.take(index).contains('.')) ||
                                    (index == 0 && c == '-')
                        }
                        onDeviceStateChange(deviceState?.copy(manualScore = filtered))
                    },
                    keyboardType = KeyboardType.Number,
                    isEnabled = enabled
                )
            }
        }
        val monitored = appTypesList.firstOrNull { it.appTypeId == 3 }
        if (monitored != null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                AppRadioButton(
                    checked = monitored.appTypeId == selected?.appTypeId,
                    onCheckedChange = {
                        onDeviceStateChange(deviceState?.copy(selectedAppType = monitored))
                    },
                    label = monitored.name ?: "Monitored",
                    isEnabled = enabled
                )

                FormDropdown<AppCategoryLevel>(
                    options = appCategoryLevelsList,
                    selectedOption = deviceState?.selectedCategoryLevel,
                    onOptionSelected = {
                        onDeviceStateChange(deviceState?.copy(selectedCategoryLevel = it))
                    },
                    getLabel = { state -> state.categoryLevelCD ?: "" },
                    placeholder = "Select...",
                    validator = null,
                    isEnabled = enabled
                )
            }
        }
        val unacceptable = appTypesList.firstOrNull { it.appTypeId == 2 }
        if (unacceptable != null) {
            AppRadioButton(
                checked = unacceptable.appTypeId == selected?.appTypeId,
                onCheckedChange = {
                    onDeviceStateChange(deviceState?.copy(selectedAppType = unacceptable))
                },
                label = unacceptable.name ?: "Unacceptable",
                isEnabled = enabled
            )
        }
    }
}

@Composable
private fun ReviewerNotes(viewModel: EditAppViewModel) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Reviewer Notes", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

            }
            FormTextField(
                viewModel.reviewerNotes.value,
                { viewModel.reviewerNotes.value = it },
                height = 80.dp,
                multiLine = true,
            )
        }
    }
}

@Composable
private fun SameCategoryApps(
    viewModel: EditAppViewModel, appGroupsList: List<AppGroup>,
    onAddClick: () -> Unit
) {
    val dataState by viewModel.dataState.collectAsState()
    val selectedAppGroup by viewModel.selectedAppGroup.collectAsState()

    CustomElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                FormDropdown<AppGroup>(
                    modifier = Modifier.weight(1f),
                    options = appGroupsList,
                    selectedOption = selectedAppGroup,
                    onOptionSelected = { viewModel.selectAppGroup(it) },
                    getLabel = { state -> state.name ?: "" },
                    label = stringResource(R.string.app_group_name),
                    placeholder = "Select...",
                    showClearButton = selectedAppGroup != null,
                    onClearDropDown = { viewModel.selectAppGroup(null) },
                    validator = null,
                )
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = {
                        onAddClick()
                    }, modifier = Modifier.size(30.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "App Group List", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = LocalColors.current.dialogColor
                    )
                )

            }
            when (dataState.sameCategoryAppsListState) {

                DataState.Loading ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }

                DataState.NoDataFound ->
                    NoContentView("No Apps Found", null)

                DataState.Success ->
                    dataState.sameCategoryAppsList.forEach { app ->
                        SameCategoryAppInfo(
                            app,
                            viewModel.selectedSameCategoryApps.contains(app),
                            {
                                if (viewModel.selectedSameCategoryApps.contains(app)) {
                                    viewModel.selectedSameCategoryApps.remove(app)
                                } else {
                                    viewModel.selectedSameCategoryApps.add(app)
                                }
                            }
                        )
                    }

                else -> {}
            }
        }
    }
}

@Composable
private fun SameCategoryAppInfo(app: App, checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
//        AppCheckbox(
//            checked = checked,
//            onCheckedChange = onCheckedChange,
//            labelStyle = TextStyle(
//                fontSize = 8.sp,
//                color = MaterialTheme.colorScheme.onSurface
//            ),
//            size = 15.dp,
//        )
        CustomElevatedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.app_name_field_title),
                    text = app.appName ?: "N/A",
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                ) {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.app_platform),
                        text = app.appPlatform ?: "N/A",
                    )
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.app_package_name),
                        text = app.appPackageName ?: "N/A",
                    )
                }
            }
        }
    }
}

@Composable
private fun UsageRecords(
    viewModel: EditAppViewModel
) {
    val dataState by viewModel.dataState.collectAsState()
    CustomElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "5 Usage Of App(s) ${dataState.appInfo.appName} Control within 30 days",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = LocalColors.current.dialogColor
                    )
                )
            }
            when (dataState.appEventsState) {

                DataState.Loading ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }

                DataState.NoDataFound ->
                    NoContentView("No Usage Found", null)

                DataState.Success ->
                    dataState.appEventsList.forEach { event ->
                        UsageRecordCard(event, {})
                    }

                else -> {}
            }
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun GreetingPreview() {
//    WeatecTheme {
//        val savedStateHandle = SavedStateHandle(mapOf("route" to EditApp(id = 5)))
//        EditAppScreen(
//            EditAppViewModel(
//                savedStateHandle = savedStateHandle,
//                getAppDetailsUseCase = GetAppDetailsUseCase(
//                    AppsRepositoryImpl(
//                        LocalContext.current,
//                        AppsServiceStub()
//                    )
//                ),
//                getAppGroupsUseCase = GetAllAppGroupsUseCase(
//                    AppsRepositoryImpl(
//                        LocalContext.current,
//                        AppsServiceStub()
//                    )
//                ),
//                getInstallerSourcesUseCase = GetInstallerSourcesUseCase(
//                    AppsRepositoryImpl(
//                        LocalContext.current,
//                        AppsServiceStub()
//                    )
//                )
//            ),
//            onBackClick = {}
//        )
//    }
//}