package com.example.weatec.features.apps.presentation.edit_app_screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.SavedStateHandle
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.AppRadioButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.MultiSelectDropDown
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppsRepositoryImpl
import com.example.weatec.features.apps.data.CategoryLevel
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.data.api.AppsServiceStub
import com.example.weatec.features.apps.domain.usecase.GetAppDetailsUseCase
import com.example.weatec.features.apps.navigation.EditApp
import com.example.weatec.features.apps.presentation.add_app_group_dialog.AddAppGroupDialog
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun EditAppScreen(
    viewModel: EditAppViewModel,
    onBackClick: () -> Unit,
) {

    val dataState by viewModel.dataState.collectAsState()
    var showAddDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.edit_app_list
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
                }
            })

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
                AppInfoCard(viewModel.appInfo.value, viewModel, onAddClick = {
                    showAddDialog.value = true
                })
            }

            item {
                AppImageCard()
            }

            item {
                UsageCountInfoCard(viewModel.appInfo.value)
            }

            item {
                CategorizationInfoCard(viewModel)
            }

            item {
                SameCategoryApps(viewModel)
            }

            item {
                InstallerSourceForApp(viewModel)
            }

            item {
                ReviewerNotes(viewModel)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
                    AppOutlinedFilledButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.delete),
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
                    ) { showDeleteDialog.value = true }
                    AppFilledButton(
                        modifier = Modifier.weight(1f), text = stringResource(R.string.save)
                    ) {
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
            showAddDialog.value = false
        })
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
//                viewModel.deleteDevice()
            },
            onCancel = {
                showDeleteDialog.value = false
            }
        )
    }

}

@Composable
private fun AppInfoCard(info: App, viewModel: EditAppViewModel, onAddClick: () -> Unit) {

    val dataState by viewModel.dataState.collectAsState()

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

            FormDropdown<AppGroup>(
                options = dataState.appGroupsList,
                selectedOption = viewModel.selectedAppGroup.value,
                onOptionSelected = { viewModel.selectedAppGroup.value = it },
                getLabel = { state -> state.name ?: "" },
                label = stringResource(R.string.app_group_name) + ":",
                placeholder = "Select...",
                showClearButton = viewModel.selectedAppGroup.value != null,
                onClearDropDown = { viewModel.selectedAppGroup.value = null },
                validator = null,
            )

            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End
            ) {
                AppFilledButton(
                    text = stringResource(R.string.add_group_name),
                ) {
                    onAddClick()
                }
            }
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
private fun UsageCountInfoCard(info: App) {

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
                            text = "0",
                        )
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.other_devices),
                            text = "0",
                        )
                    }
                }
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.last_modified_date),
                    text = if (info.modifiedDate != null) formatDateString(
                        info.modifiedDate, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "",
                )
            }
        }
    }
}

@Composable
private fun CategorizationInfoCard(viewModel: EditAppViewModel) {

    val dataState by viewModel.dataState.collectAsState()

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
                        dataState = dataState,
                        title = stringResource(R.string.other_devices),
                        deviceState = viewModel.otherDevicesState.value,
                        onDeviceStateChange = {
                            viewModel.updateOtherDeviceState(it)
                        },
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
                        dataState = dataState,
                        title = stringResource(R.string.phones),
                        deviceState = viewModel.phonesState.value,
                        onDeviceStateChange = {
                            viewModel.updatePhoneState(it)
                        },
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
                        dataState = dataState,
                        title = stringResource(R.string.other_mdm),
                        deviceState = viewModel.otherMDMState.value,
                        onDeviceStateChange = {
                            viewModel.updateOtherMDMState(it)
                        },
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
                        dataState = dataState,
                        title = stringResource(R.string.phones_mdm),
                        deviceState = viewModel.phonesMDMState.value,
                        onDeviceStateChange = {
                            viewModel.updatePhonesMDMState(it)
                        },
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
    dataState: DataState,
    deviceState: DeviceState?,
    onDeviceStateChange: (DeviceState?) -> Unit,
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

        FormDropdown<AppGuidelineCategory>(
            options = dataState.guidelinesCategoriesList,
            selectedOption = deviceState?.selectedGuideline,
            onOptionSelected = {
                onDeviceStateChange(deviceState?.copy(selectedGuideline = it))
            },
            getLabel = { state -> state.name ?: "" },
            placeholder = "Select...",
//            showClearButton = deviceState?.value?.selectedGuideline != null,
//            onClearDropDown = {
//                deviceState?.value = deviceState.value?.copy(selectedGuideline = null)
//            },
            validator = null,
            isEnabled = enabled
        )

        val selected = deviceState?.selectedCategory
//        if (selected != null) {

        AppRadioButton(
            checked = selected == DeviceCategoryState.Private,
            onCheckedChange = {
                onDeviceStateChange(deviceState?.copy(selectedCategory = DeviceCategoryState.Private))
            },
            label = DeviceCategoryState.Private.label,
            isEnabled = enabled
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
        ) {
            AppRadioButton(
                checked = selected == DeviceCategoryState.PrivateUnless,
                onCheckedChange = {
                    onDeviceStateChange(deviceState?.copy(selectedCategory = DeviceCategoryState.PrivateUnless))
                },
                label = DeviceCategoryState.PrivateUnless.label,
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
                keyboardType = KeyboardType.Number
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
        ) {
            AppRadioButton(
                checked = selected == DeviceCategoryState.Monitored,
                onCheckedChange = {
                    onDeviceStateChange(deviceState?.copy(selectedCategory = DeviceCategoryState.Monitored))
                },
                label = DeviceCategoryState.Monitored.label,
                isEnabled = enabled
            )

            FormDropdown<CategoryLevel>(
                options = dataState.categoryLevelsList,
                selectedOption = deviceState?.selectedCategoryLevel,
                onOptionSelected = {
                    onDeviceStateChange(deviceState?.copy(selectedCategoryLevel = it))
                },
                getLabel = { state -> state.categoryLevelCD ?: "" },
                placeholder = "Select...",
//                    showClearButton = deviceState.value?.selectedCategoryLevel != null,
//                    onClearDropDown = {
//                        deviceState.value = deviceState.value?.copy(selectedCategoryLevel = null)
//                    },
                validator = null,
                isEnabled = enabled
            )
        }

        AppRadioButton(
            checked = selected == DeviceCategoryState.Unacceptable,
            onCheckedChange = {
                onDeviceStateChange(deviceState?.copy(selectedCategory = DeviceCategoryState.Unacceptable))
            },
            label = DeviceCategoryState.Unacceptable.label,
            isEnabled = enabled
        )
//        }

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
                height = 140.dp,
                multiLine = true,
            )
        }
    }
}

@Composable
private fun InstallerSourceForApp(viewModel: EditAppViewModel) {
    val dataState by viewModel.dataState.collectAsState()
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
                    "Enable/Disable Installer Source For App", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

            }

            MultiSelectDropDown<InstallerSource>(
                minHeight = 40.dp,
                options = dataState.installerSourcesList,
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
//                isLoading = showCongregationGroupsLoading.value,
                validator = null,
            )

        }
    }
}

@Composable
private fun SameCategoryApps(viewModel: EditAppViewModel) {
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
                    "App Group List", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

            }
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

        }
    }
}

@Composable
private fun SameCategoryAppInfo(app: App, checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppCheckbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            labelStyle = TextStyle(
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            size = 15.dp,
        )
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

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        val savedStateHandle = SavedStateHandle(mapOf("route" to EditApp(id = 5)))
        EditAppScreen(
            EditAppViewModel(
                savedStateHandle = savedStateHandle,
                getAppDetailsUseCase = GetAppDetailsUseCase(
                    AppsRepositoryImpl(
                        LocalContext.current,
                        AppsServiceStub()
                    )
                )
            ),
            onBackClick = {}
        )
    }
}