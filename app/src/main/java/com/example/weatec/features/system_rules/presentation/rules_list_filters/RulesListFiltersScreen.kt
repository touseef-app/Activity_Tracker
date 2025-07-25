package com.example.weatec.features.system_rules.presentation.rules_list_filters

import android.icu.util.TimeZone
import android.text.BoringLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.User
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.IntValidator
import com.example.weatec.core.utils.ScoreValidator
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.incidents.data.IncidentListFilters
import com.example.weatec.features.system_rules.data.RuleDevice
import com.example.weatec.features.system_rules.data.RuleType
import com.example.weatec.features.system_rules.data.RuleUser
import com.example.weatec.features.system_rules.data.RulesListFilters
import com.example.weatec.features.system_rules.presentation.CommonDataViewModel
import com.example.weatec.ui.theme.LocalColors

@Composable
fun RulesListFiltersScreen(
    commonDataViewModel: CommonDataViewModel = hiltViewModel(),
    filters: RulesListFilters,
    onActionClick: (RulesListFilters) -> Unit,
    onResetFiltersClick: () -> Unit,
    onCloseClick: () -> Unit
) {

    val ruleType = remember { mutableStateOf<RuleType?>(filters.ruleType) }
    val pointsType = remember { mutableStateOf<String?>(filters.pointsType) }
    val group = remember { mutableStateOf<CongregationGroup?>(filters.group) }
    val finalYN = remember { mutableStateOf<String?>(filters.finalYN) }
    val keywordURL = remember { mutableStateOf<String?>(filters.keywordURL) }
    val user = remember { mutableStateOf<RuleUser?>(filters.user) }
    val device = remember { mutableStateOf<RuleDevice?>(filters.device) }
    var startDate = remember { mutableStateOf(filters.startDate) }
    var endDate = remember { mutableStateOf(filters.endDate) }
    var pointsFrom = remember { mutableStateOf(filters.pointsFrom) }
    var pointsTo = remember { mutableStateOf(filters.pointsTo) }
    val showExpiredRules =
        remember { mutableStateOf<Boolean?>(filters.showExpiredTempRules) }
    val showInActiveRules = remember { mutableStateOf<Boolean?>(filters.showInactiveRules) }

    val filtersState by commonDataViewModel.dataState.collectAsState()

    LaunchedEffect(Unit) {
        commonDataViewModel.getRuleTypes()
        commonDataViewModel.getGroups()
        commonDataViewModel.getUsers()
        commonDataViewModel.getDevices()
    }

    CustomDialog(
        primaryButtonTitle = stringResource(R.string.search), onPrimaryClick = {
            onActionClick(
                RulesListFilters(
                    ruleType = ruleType.value,
                    pointsType = pointsType.value,
                    group = group.value,
                    finalYN = finalYN.value,
                    keywordURL = keywordURL.value,
                    user = user.value,
                    device = device.value,
                    startDate = startDate.value,
                    endDate = endDate.value,
                    pointsTo = pointsTo.value,
                    pointsFrom = pointsFrom.value,
                    showInactiveRules = showInActiveRules.value,
                    showExpiredTempRules = showExpiredRules.value
                )
            )
        }, secondaryButtonTitle = "Reset", onSecondaryClick = {
            onResetFiltersClick()
        }, onCloseClick = onCloseClick
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                keywordURL.value ?: "",
                { keywordURL.value = it.ifEmpty { null } },
                label = stringResource(R.string.url_keyword) + ":",
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown<RuleType>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.ruleTypes,
                    selectedOption = ruleType.value,
                    onOptionSelected = { ruleType.value = it },
                    getLabel = { state -> state.ruleTypeCd ?: "" },
                    label = stringResource(R.string.rule_type) + ":",
                    placeholder = "Select...",
                    isLoading = filtersState.ruleTypesState == DataState.Loading,
                    showClearButton = ruleType.value != null,
                    onClearDropDown = { ruleType.value = null },
                    validator = null,
                )

                FormDropdown<String>(
                    modifier = Modifier.weight(1f),
                    options = listOf("ABSOLUTE", "PERCENT"),
                    selectedOption = pointsType.value,
                    onOptionSelected = { pointsType.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.points_type) + ":",
                    placeholder = "Select...",
                    showClearButton = pointsType.value != null,
                    onClearDropDown = { pointsType.value = null },
                    validator = null,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown<CongregationGroup>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.groupsList,
                    selectedOption = group.value,
                    onOptionSelected = { group.value = it },
                    getLabel = { state -> state.name ?: "" },
                    label = stringResource(R.string.group) + ":",
                    placeholder = "Select...",
                    isLoading = filtersState.groupsState == DataState.Loading,
                    showClearButton = group.value != null,
                    onClearDropDown = { group.value = null },
                    validator = null,
                )

                FormDropdown<String>(
                    modifier = Modifier.weight(1f),
                    options = listOf("Y", "N"),
                    selectedOption = finalYN.value,
                    onOptionSelected = { finalYN.value = it },
                    getLabel = { it },
                    label = stringResource(R.string.final_yn) + ":",
                    placeholder = "Select...",
                    showClearButton = finalYN.value != null,
                    onClearDropDown = { finalYN.value = null },
                    validator = null,
                )
            }
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown<RuleUser>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.usersList,
                    selectedOption = user.value,
                    onOptionSelected = { user.value = it },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.user) + ":",
                    placeholder = "Select...",
                    isLoading = filtersState.usersState == DataState.Loading,
                    showClearButton = user.value != null,
                    onClearDropDown = { user.value = null },
                    validator = null,
                )
                FormDropdown<RuleDevice>(
                    modifier = Modifier.weight(1f),
                    options = filtersState.devicesList,
                    selectedOption = device.value,
                    onOptionSelected = { device.value = it },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.device) + ":",
                    placeholder = "Select...",
                    isLoading = filtersState.devicesState == DataState.Loading,
                    showClearButton = device.value != null,
                    onClearDropDown = { device.value = null },
                    validator = null,
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = pointsFrom.value ?: "",
                    onValueChange = {
                        val filtered = it.filterIndexed { index, c ->
                            c.isDigit()
                        }
                        pointsFrom.value = filtered.ifEmpty { null }
                    },
                    label = stringResource(R.string.points_from) + ":",
                    keyboardType = KeyboardType.Number,
                    validator = IntValidator(fieldName = "Point From", isNullable = true),
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = pointsTo.value ?: "",
                    onValueChange = {
                        val filtered = it.filterIndexed { index, c ->
                            c.isDigit()
                        }
                        pointsTo.value = filtered.ifEmpty { null }
                    },
                    label = stringResource(R.string.to) + ":",
                    keyboardType = KeyboardType.Number,
                    validator = IntValidator(fieldName = "Point To", isNullable = true),
                )
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = startDate.value ?: "",
                    onValueChange = { startDate.value = it },
                    label = stringResource(R.string.start_date) + ":",
                    inputFormat = IncidentListFilters.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )
                DatePickerTextField(
                    modifier = Modifier.weight(1f),
                    value = endDate.value ?: "",
                    onValueChange = { endDate.value = it },
                    label = stringResource(R.string.end_date) + ":",
                    inputFormat = IncidentListFilters.DATE_FORMAT,
                    displayFormat = "yyyy-MM-dd",
                    timeZone = TimeZone.getTimeZone("UTC")
                )
            }

            Row(
                modifier = Modifier.padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                AppCheckbox(
                    showExpiredRules.value == true,
                    onCheckedChange = { showExpiredRules.value = it },
                    label = "Show Expired Temp Rules",
                    modifier = Modifier.weight(1f),
                    labelStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = LocalColors.current.textFieldHint,
                    ),
                )
                AppCheckbox(
                    showInActiveRules.value == true,
                    onCheckedChange = { showInActiveRules.value = it },
                    label = "Show Inactive Rules",
                    modifier = Modifier.weight(1f),
                    labelStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = LocalColors.current.textFieldHint,
                    ),
                )
            }
        }
    }

}