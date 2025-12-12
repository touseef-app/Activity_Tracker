package com.weatec.weatecportalv3.features.system_rules.presentation.edit_rule_screen

import android.icu.util.TimeZone
import android.widget.Toast

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppRadioButton
import com.weatec.weatecportalv3.core.presentation.AppTextField
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.DateTimePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.MultiSelectDropDown
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.core.utils.NumberValidator
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.presentation.apps_list_screen.AppsListViewModel
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.system_rules.data.RuleDevice
import com.weatec.weatecportalv3.features.system_rules.data.RuleType
import com.weatec.weatecportalv3.features.system_rules.data.RuleUser
import com.weatec.weatecportalv3.features.system_rules.presentation.CommonDataViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditRuleScreen(
    viewModel: EditRuleViewModel = hiltViewModel(),
    commonDataViewModel: CommonDataViewModel = hiltViewModel(),
    appsListViewModel: AppsListViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onRuleDelete: (Rule?) -> Unit = {},
    onRuleUpdate: () -> Unit = {},
    onAllCategoryDetails: () -> Unit = {},
) {

    val context = LocalContext.current
    val showDeleteDialog = remember { mutableStateOf(false) }
    val showCloneDialog = remember { mutableStateOf(false) }

    val dataState by commonDataViewModel.dataState.collectAsState()

    LaunchedEffect(dataState.devicesTypesList) {
        viewModel.updateTempDeviceTypesList(dataState.devicesTypesList.map { it.name ?: "" })
    }

    LaunchedEffect(dataState.groupsList) {
        viewModel.updateTempGroupsList(dataState.groupsList)
    }

    LaunchedEffect(viewModel.specificUser.value) {
        if (viewModel.specificUser.value != null) {
            commonDataViewModel.getUserDevices(viewModel.specificUser.value?.userId ?: 0)
        }
    }

    LaunchedEffect(viewModel.rule.value) {
        commonDataViewModel.getDevices()
        commonDataViewModel.getRuleTypes()
        commonDataViewModel.getDeviceTypes()
        commonDataViewModel.getUsers()
        commonDataViewModel.getAppGroups()
        commonDataViewModel.getGroups()
        commonDataViewModel.getDevicesSources()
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
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onRuleUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onRuleDelete(viewModel.rule.value)
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}

            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(if (viewModel.rule.value?.pointsRuleId != null) R.string.edit_system_rule else R.string.create_system_rule),
            onLeftClick = {
                onBackClick()
            },
            rightView = {
                if (viewModel.rule.value?.pointsRuleId != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        if (PermissionsManager.canViewModule(Module.Rules.Clone)) {
                            IconButton(
                                onClick = {
                                    showCloneDialog.value = true
                                },
                                modifier = Modifier.size(24.dp),
                                content = {
                                    Image(
                                        painterResource(R.drawable.ic_clone),
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(20.dp),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                                    )
                                }
                            )
//                            Image(
//                                painterResource(R.drawable.ic_clone),
//                                contentDescription = null,
//                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
//                                modifier = Modifier
//                                    .clickable(onClick = {
//                                        showCloneDialog.value = true
//                                    }),
//                            )
                        }
                        if (PermissionsManager.canViewModule(Module.Rules.Delete)) {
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
//                            Image(
//                                painterResource(R.drawable.ic_trash),
//                                contentDescription = null,
//                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
//                                modifier = Modifier
//                                    .clickable(onClick = {
//                                        showDeleteDialog.value = true
//                                    }),
//                            )
                        }
                    }
                }
            })

        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            if (viewModel.rule.value != null) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {
                    item {
                        RuleInfoCard(viewModel, commonDataViewModel)
                    }

                    item {
                        RulePointsCard(viewModel)
                    }

                    item {
                        RuleOtherInfoCard(viewModel)
                    }

                    item {
                        MoreCriteriaCard(viewModel, commonDataViewModel, appsListViewModel)
                    }

                    if (viewModel.rule.value?.pointsRuleId != null) {
                        item {
                            RuleCommentsCard(viewModel)
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                        ) {
                            AppOutlinedFilledButton(
                                text = "All Category Details",
                                modifier = Modifier.weight(1f)
                            ) {
                                onAllCategoryDetails()
                            }
                        }
                    }

                    if (PermissionsManager.canViewModule(Module.Rules.Update)) {
                        item {
                            AppFilledButton(
                                text = stringResource(id = R.string.save),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                viewModel.validateForm.value = true
                                viewModel.onSave()
                            }
                        }
                    }
                }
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
                viewModel.onDelete()
            },
            onCancel = {
                showDeleteDialog.value = false
            }
        )
    }

    if (showCloneDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "Would you like to clone this rule?",
            actionTitle = "Clone",
            cancelTitle = "Cancel",
            onAction = {
                showCloneDialog.value = false
                viewModel.onClone()
            },
            onCancel = {
                showCloneDialog.value = false
            }
        )
    }
}

@Composable
private fun RuleInfoCard(viewModel: EditRuleViewModel, commonDataViewModel: CommonDataViewModel) {

    val dataState by commonDataViewModel.dataState.collectAsState()

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.rule_info),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            FormTextField(
                viewModel.keywordsURL.value,
                { viewModel.keywordsURL.value = it },
                label = stringResource(R.string.url_keyword),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                DateTimePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = viewModel.startDate.value ?: "",
                    onValueChange = { viewModel.startDate.value = it },
                    label = stringResource(R.string.start_date) + "*",
                    inputFormat = "yyyy-MM-dd HH:mm:ss",
                    displayFormat = "dd/MM/yyyy HH:mm:ss",
                    timeZone = TimeZone.getTimeZone("UTC")
                )
                DateTimePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = viewModel.endDate.value ?: "",
                    onValueChange = { viewModel.endDate.value = it },
                    label = stringResource(R.string.end_date) + "*",
                    inputFormat = "yyyy-MM-dd HH:mm:ss",
                    displayFormat = "dd/MM/yyyy HH:mm:ss",
                    timeZone = TimeZone.getTimeZone("UTC")
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown<RuleType>(
                    modifier = Modifier.weight(1f),
                    options = dataState.ruleTypes,
                    selectedOption = viewModel.ruleType.value,
                    onOptionSelected = { viewModel.ruleType.value = it },
                    getLabel = { state -> state.ruleTypeCd ?: "" },
                    label = stringResource(R.string.rule_type) + "*",
                    placeholder = "Select...",
                    isLoading = dataState.ruleTypesState == DataState.Loading,
                    showClearButton = viewModel.ruleType.value != null,
                    onClearDropDown = { viewModel.ruleType.value = null },
                    validator = DropDownValidator(stringResource(R.string.rule_type)),
                    isFormSubmit = viewModel.validateForm.value
                )

                FormDropdown<String>(
                    modifier = Modifier.weight(1f),
                    options = listOf("ABSOLUTE", "PERCENT"),
                    selectedOption = viewModel.pointsType.value,
                    onOptionSelected = { viewModel.pointsType.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.points_type) + "*",
                    placeholder = "Select...",
                    showClearButton = viewModel.pointsType.value != null,
                    onClearDropDown = { viewModel.pointsType.value = null },
                    validator = DropDownValidator(stringResource(R.string.points_type)),
                    isFormSubmit = viewModel.validateForm.value
                )
            }
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown<String>(
                    modifier = Modifier.weight(1f),
                    options = listOf(
                        "Sunday",
                        "Monday",
                        "Tuesday",
                        "Wednesday",
                        "Thursday",
                        "Friday",
                        "Saturday"
                    ),
                    selectedOption = viewModel.dayOfWeek.value,
                    onOptionSelected = { viewModel.dayOfWeek.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.day_of_week),
                    placeholder = "Select...",
                    showClearButton = viewModel.dayOfWeek.value != null,
                    onClearDropDown = { viewModel.dayOfWeek.value = null },
                )
                FormTextField(
                    viewModel.email.value ?: "",
                    { viewModel.email.value = it.ifEmpty { null } },
                    label = stringResource(R.string.email_text),
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                "*For whole day just select Day of week. Start and end time will be automatically set to 24 hours.",
                style = TextStyle(
                    color = LocalColors.current.dialogColor,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            )

        }
    }
}

@Composable
private fun RulePointsCard(viewModel: EditRuleViewModel) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.points_details),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.pointsAdjustNr.value ?: "",
                    {
                        viewModel.pointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.url_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(fieldName = "Points adjust nr", isNullable = false),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.appPointsAdjustNr.value ?: "",
                    {
                        viewModel.appPointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.app_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "App Points adjust nr",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.phonePointsAdjustNr.value ?: "",
                    {
                        viewModel.phonePointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.phone_url) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "Phone Points adjust nr",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.phoneAppPointsAdjustNr.value ?: "",
                    {
                        viewModel.phoneAppPointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.phone_app) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "Phone App Points adjust nr",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.maxScoreNr.value ?: "",
                    {
                        viewModel.maxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.url_max_points),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(fieldName = "URL Max Points"),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.appMaxScoreNr.value ?: "",
                    {
                        viewModel.appMaxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.app_max_points),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(fieldName = "App Max Points"),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.phoneMaxScoreNr.value ?: "",
                    {
                        viewModel.phoneMaxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.phone_url_max_points),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(fieldName = "Phone URL Max Points"),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.phoneAppMaxScoreNr.value ?: "",
                    {
                        viewModel.phoneAppMaxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.phone_app_max_points),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(fieldName = "Phone App Max Points"),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.mdmOtherPointsAdjustNr.value ?: "",
                    {
                        viewModel.mdmOtherPointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_other_url_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM other points adjust nr",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.mdmOtherAppPointsAdjustNr.value ?: "",
                    {
                        viewModel.mdmOtherAppPointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_other_app_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM other app points",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.mdmPointsAdjustNr.value ?: "",
                    {
                        viewModel.mdmPointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_url_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM points adjust nr",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.mdmAppPointsAdjustNr.value ?: "",
                    {
                        viewModel.mdmAppPointsAdjustNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_app_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM app points adjust nr",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.mdmOtherMaxScoreNr.value ?: "",
                    {
                        viewModel.mdmOtherMaxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_other_url_max_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM Other URL Max Points",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.mdmOtherAppMaxScoreNr.value ?: "",
                    {
                        viewModel.mdmOtherAppMaxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_other_app_max_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM Other App Max Points",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsTextField(
                    viewModel.mdmMaxScoreNr.value ?: "",
                    {
                        viewModel.mdmMaxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_url_max_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM URL Max Points",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
                PointsTextField(
                    viewModel.mdmAppMaxScoreNr.value ?: "",
                    {
                        viewModel.mdmAppMaxScoreNr.value = it.ifEmpty { null }
                    },
                    label = stringResource(R.string.mdm_app_max_points) + "*",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    validator = NumberValidator(
                        fieldName = "MDM App Max Points",
                        isNullable = false
                    ),
                    isFormSubmit = viewModel.validateForm.value,
                )
            }
        }
    }
}

@Composable
private fun RuleCommentsCard(viewModel: EditRuleViewModel) {

    val focusManager = LocalFocusManager.current

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.comments),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            viewModel.ruleComments.map {

                CustomElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    addShadow = false
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_cards_content)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_cards_content))
                    ) {
                        Text(
                            it.comment ?: "",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontFamily = primaryFontFamily,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (PermissionsManager.canViewModule(Module.Rules.AddComment)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppTextField(
                        viewModel.newComment.value,
                        { viewModel.newComment.value = it },
                        placeholder = "Add Comment",
                        borderColor = LocalColors.current.textFieldHint,
                        textStyle = TextStyle(
                            fontSize = 12.sp, color = LocalColors.current.textFieldHint
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = LocalColors.current.textFieldHint
                        ), contentPadding = PaddingValues(vertical = 0.dp), onClick = {
                            if (!viewModel.newComment.value.isEmpty()) {
                                focusManager.clearFocus()
                                viewModel.saveComment(viewModel.newComment.value)
                            }
                        }) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.AutoMirrored.Default.Send,
                                contentDescription = null,
                            )
                            Text("save", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleOtherInfoCard(viewModel: EditRuleViewModel) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.other_info),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                PointsCheckBox(
                    viewModel.temporaryRule.value == true,
                    onCheckedChange = { viewModel.temporaryRule.value = it },
                    label = "Temporary Rule",
                )
                PointsCheckBox(
                    viewModel.skipInitialReview.value == true,
                    onCheckedChange = { viewModel.skipInitialReview.value = it },
                    label = "Skip Initial Review",
                )
                PointsCheckBox(
                    viewModel.activeYN.value == true,
                    onCheckedChange = { viewModel.activeYN.value = it },
                    label = "Active",
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                Text(
                    "Final Y/N*",
                    style = TextStyle(
                        color = LocalColors.current.dialogColor,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                )
                AppRadioButton(
                    checked = viewModel.finalYN.value,
                    onCheckedChange = {
                        viewModel.finalYN.value = it
                    },
                    label = "Yes",
                )
                AppRadioButton(
                    checked = !viewModel.finalYN.value,
                    onCheckedChange = {
                        viewModel.finalYN.value = !it
                    },
                    label = "NO",
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    Text(
                        "Date Created: " + formatDateString(
                            viewModel.createdAt.value,
                            outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ),
                        style = TextStyle(
                            color = LocalColors.current.dialogColor,
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    )
                    Text(
                        "Date Modified: " + formatDateString(
                            viewModel.modifiedAt.value,
                            outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        ),
                        style = TextStyle(
                            color = LocalColors.current.dialogColor,
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreCriteriaCard(
    viewModel: EditRuleViewModel,
    commonDataViewModel: CommonDataViewModel,
    appsListViewModel: AppsListViewModel
) {

    val dataState by commonDataViewModel.dataState.collectAsState()
    val isLoadingMoreApps = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        appsListViewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    isLoadingMoreApps.value = true
                }

                else -> {
                    isLoadingMoreApps.value = false
                }
            }
        }
    }

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.more_criteria),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            PointsCheckBox(
                viewModel.applyToSpecificUser.value,
                onCheckedChange = {
                    viewModel.applyToSpecificUser.value = it
                    if (it == false) {
                        viewModel.specificUser.value = null
                        viewModel.specificDevice.value = null
                    }
                },
                label = "Apply this rule to specific user",
            )
            if (viewModel.applyToSpecificUser.value) {
                FormDropdown<RuleUser>(
                    modifier = Modifier,
                    options = dataState.usersList,
                    selectedOption = viewModel.specificUser.value,
                    onOptionSelected = {
                        viewModel.specificUser.value = it
                        viewModel.specificDevice.value = null
                    },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.user) + ":",
                    placeholder = "Select...",
                    isLoading = dataState.usersState == DataState.Loading,
                    showClearButton = viewModel.specificUser.value != null,
                    onClearDropDown = {
                        viewModel.specificUser.value = null
                        viewModel.specificDevice.value = null
                    },
                    validator = null,
                )
            }

            PointsCheckBox(
                viewModel.applyToSpecificDevice.value,
                onCheckedChange = {
                    viewModel.applyToSpecificDevice.value = it
                    if (it == false) {
                        viewModel.specificDevice.value = null
                    }
                },
                label = "Apply this rule to specific device",
            )
            if (viewModel.applyToSpecificDevice.value) {
                FormDropdown<RuleDevice>(
                    modifier = Modifier,
                    options = if (viewModel.specificUser.value != null) dataState.userDevicesList else dataState.devicesList,
                    selectedOption = viewModel.specificDevice.value,
                    onOptionSelected = { viewModel.specificDevice.value = it },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.device) + ":",
                    placeholder = "Select...",
                    isLoading = dataState.devicesState == DataState.Loading,
                    showClearButton = viewModel.specificDevice.value != null,
                    onClearDropDown = { viewModel.specificDevice.value = null },
                    validator = null,
                )
            }

            PointsCheckBox(
                viewModel.applyToSpecificDeviceType.value,
                onCheckedChange = {
                    viewModel.applyToSpecificDeviceType.value = it
                    if (it == false) {
                        viewModel.specificDeviceTypes.clear()
                    }
                },
                label = "Apply this rule to specific device type",
            )
            if (viewModel.applyToSpecificDeviceType.value) {
                MultiSelectDropDown<String>(
                    minHeight = 40.dp,
                    options = viewModel.tempDeviceTypesList,
                    selectedOptions = viewModel.specificDeviceTypes,
                    onOptionSelected = { selectedItem ->
                        viewModel.specificDeviceTypes.add(selectedItem)
                        viewModel.updateTempDeviceTypesList(dataState.devicesTypesList.map {
                            it.name ?: ""
                        })
                    },
                    onOptionRemoved = { removedItem ->
                        viewModel.specificDeviceTypes.remove(removedItem)
                        viewModel.updateTempDeviceTypesList(dataState.devicesTypesList.map {
                            it.name ?: ""
                        })
                    },
                    modifier = Modifier.fillMaxWidth(),
                    getLabel = { it },
                    label = "Device Type",
                    placeholder = "Select",
                    validator = null,
                )
            }

            PointsCheckBox(
                viewModel.applyToSpecificUsageType.value,
                onCheckedChange = {
                    viewModel.applyToSpecificUsageType.value = it
                    if (it == false) {
                        viewModel.specificUsageType.value = null
                    }
                },
                label = "Apply this rule to specific usage type",
            )
            if (viewModel.applyToSpecificUsageType.value) {
                FormDropdown<DropdownItem>(
                    modifier = Modifier,
                    options = viewModel.usageTypesList,
                    selectedOption = viewModel.specificUsageType.value,
                    onOptionSelected = { viewModel.specificUsageType.value = it },
                    getLabel = { it.label },
                    label = stringResource(R.string.usage_type) + ":",
                    placeholder = "Select...",
                    showClearButton = viewModel.specificUsageType.value != null,
                    onClearDropDown = { viewModel.specificUsageType.value = null },
                    validator = null,
                )
            }

            PointsCheckBox(
                viewModel.applyToSpecificApp.value,
                onCheckedChange = {
                    viewModel.applyToSpecificApp.value = it
                    if (it == false) {
                        viewModel.specificApp.value = null
                    }
                },
                label = "Apply this rule to specific app",
            )
            if (viewModel.applyToSpecificApp.value) {
                FormDropdown<App>(
                    modifier = Modifier,
                    options = appsListViewModel.apps.value,
                    selectedOption = appsListViewModel.apps.value.firstOrNull({ it.appName == viewModel.specificApp.value }),
                    onOptionSelected = { viewModel.specificApp.value = it.appName },
                    getLabel = { it.appName ?: "" },
                    label = stringResource(R.string.app_name_field_title) + ":",
                    placeholder = "Select...",
                    showClearButton = viewModel.specificApp.value != null,
                    onClearDropDown = { viewModel.specificApp.value = null },
                    validator = null,
                    isLoadNextPage = isLoadingMoreApps.value,
                    loadNextPage = {
                        appsListViewModel.loadNextPage()
                    }
                )
            }

            PointsCheckBox(
                viewModel.applyToSpecificAppGroup.value,
                onCheckedChange = {
                    viewModel.applyToSpecificAppGroup.value = it
                    if (it == false) {
                        viewModel.specificAppGroup.value = null
                    }
                },
                label = "Apply this rule to specific app group",
            )
            if (viewModel.applyToSpecificAppGroup.value) {
                FormDropdown<AppGroup>(
                    modifier = Modifier,
                    options = dataState.appGroupsList,
                    selectedOption = dataState.appGroupsList.firstOrNull { it.id == viewModel.specificAppGroup.value },
                    onOptionSelected = { viewModel.specificAppGroup.value = it.id },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.app_group) + ":",
                    placeholder = "Select...",
                    showClearButton = viewModel.specificAppGroup.value != null,
                    onClearDropDown = { viewModel.specificAppGroup.value = null },
                    validator = null,
                )
            }

            PointsCheckBox(
                viewModel.applyToSpecificGroups.value,
                onCheckedChange = {
                    viewModel.applyToSpecificGroups.value = it
                    if (it == false) {
                        viewModel.specificGroups.clear()
                    }
                },
                label = "Apply this rule to specific group(s)",
            )
            if (viewModel.applyToSpecificGroups.value) {
                MultiSelectDropDown<CongregationGroup>(
                    minHeight = 40.dp,
                    options = viewModel.tempGroupsList,
                    selectedOptions = viewModel.specificGroups,
                    onOptionSelected = { selectedItem ->
                        viewModel.specificGroups.add(selectedItem)
                        viewModel.updateTempGroupsList(dataState.groupsList)
                    },
                    onOptionRemoved = { removedItem ->
                        viewModel.specificGroups.remove(removedItem)
                        viewModel.updateTempGroupsList(dataState.groupsList)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    getLabel = { it.name ?: "" },
                    label = "Groups",
                    placeholder = "Select",
                    validator = null,
                )
            }

            PointsCheckBox(
                viewModel.applyToSpecificDeviceSourceType.value,
                onCheckedChange = {
                    viewModel.applyToSpecificDeviceSourceType.value = it
                    if (it == false) {
                        viewModel.specificDeviceSourceType.value = null
                    }
                },
                label = "Apply this rule to specific device source type",
            )
            if (viewModel.applyToSpecificDeviceSourceType.value) {
                FormDropdown<DropdownItem>(
                    modifier = Modifier,
                    options = dataState.deviceSourcesList,
                    selectedOption = dataState.deviceSourcesList.firstOrNull({ it.value == viewModel.specificDeviceSourceType.value }),
                    onOptionSelected = { viewModel.specificDeviceSourceType.value = it.value },
                    getLabel = { it.label },
                    label = stringResource(R.string.usage_type) + ":",
                    placeholder = "Select...",
                    showClearButton = viewModel.specificDeviceSourceType.value != null,
                    onClearDropDown = { viewModel.specificDeviceSourceType.value = null },
                    validator = null,
                )
            }
        }
    }
}

@Composable
private fun PointsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    validator: NumberValidator? = null,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    label: String? = null,
    isFormSubmit: Boolean = false,
) {
    FormTextField(
        value = value,
        {
            val filtered = it.filterIndexed { index, c ->
                c.isDigit() ||
                        (c == '.' && !it.take(index).contains('.')) ||
                        (index == 0 && c == '-')
            }
            onValueChange(filtered)
        },
        label = label,
        modifier = modifier,
        keyboardType = keyboardType,
        validator = validator,
        isFormSubmit = isFormSubmit,
        textColor = if ((value.toDoubleOrNull()
                ?: 0.0) < 0.0
        ) MaterialTheme.colorScheme.error else null
    )
}

@Composable
private fun PointsCheckBox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    label: String = "",
) {
    AppCheckbox(
        checked,
        onCheckedChange = onCheckedChange,
        label = label,
        modifier = Modifier,
        labelStyle = TextStyle(
            color = LocalColors.current.textFieldHint
        ),
        colors = CheckboxDefaults.colors(
            checkedColor = MaterialTheme.colorScheme.primary,
            uncheckedColor = LocalColors.current.textFieldHint,
        ),
    )
}