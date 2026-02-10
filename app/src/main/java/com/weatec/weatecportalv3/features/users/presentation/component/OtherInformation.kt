package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.features.users.data.UserType
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.MultiSelectDropDown
import com.weatec.weatecportalv3.core.utils.DropDownValidator
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun OtherInformation(
    viewModel: OtherInformationViewModel,
    isAddingUser: Boolean,
    isUpdatingLoggedInUser: Boolean = false,
    selectedUserType: String? = null,
    onSubmit: () -> Unit
) {
    val currentUser by AppState.currentUser.collectAsState()
    val showCongregationGroupsLoading = remember { mutableStateOf(false) }
    val showDivisionAccessLoading = remember { mutableStateOf(false) }
    val showTempDivisionAccessLoading = remember { mutableStateOf(false) }
    val showWmrcListLoading = remember { mutableStateOf(false) }
    val userOtherInfoState by viewModel.otherInfoState.collectAsState()

    LaunchedEffect(selectedUserType) {
        viewModel.populateDivisionAccess()
        viewModel.populateTempDivisionAccess()
    }
    LaunchedEffect(Unit) {

        snapshotFlow { userOtherInfoState.congregationGroupsState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        showCongregationGroupsLoading.value = true
                    }
                    is DataState.Success -> {
                        showCongregationGroupsLoading.value = false
                    }
                    is DataState.Error -> {
                        showCongregationGroupsLoading.value = false
                    }
                    else -> {}
                }
            }
    }
    LaunchedEffect(Unit) {

        snapshotFlow { userOtherInfoState.divisionAccessState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        showDivisionAccessLoading.value = true
                    }
                    is DataState.Success -> {
                        showDivisionAccessLoading.value = false
                    }
                    is DataState.Error -> {
                        showDivisionAccessLoading.value = false
                    }
                    else -> {}
                }
            }
    }
    LaunchedEffect(Unit) {

        snapshotFlow { userOtherInfoState.tempDivisionAccessState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        showTempDivisionAccessLoading.value = true
                    }
                    is DataState.Success -> {
                        showTempDivisionAccessLoading.value = false
                    }
                    is DataState.Error -> {
                        showTempDivisionAccessLoading.value = false
                    }
                    else -> {}
                }
            }
    }
    LaunchedEffect(Unit) {

        snapshotFlow { userOtherInfoState.wmrcGroupState }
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
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                stringResource(R.string.other_info), style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormDropdown<CongregationGroup>(
                    userOtherInfoState.congregationGroupsList,
                    selectedOption = viewModel.otherInfo.congregationGroup,
                    onOptionSelected =
                        {
                            viewModel.otherInfo =
                                viewModel.otherInfo.copy(congregationGroup = it, wmrcGroup = null)
                            viewModel.getWmrcGroupList(it.groupId ?: 0, false)
                        },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.congregation),
                    isLoading = showCongregationGroupsLoading.value,
                    showClearButton = true,
                    onClearDropDown =
                        {
                            viewModel.otherInfo = viewModel.otherInfo.copy(
                                congregationGroup = null/*CongregationGroup()*/,
                                wmrcGroup = null
                            )
                            viewModel.getWmrcGroupList(-1, false)
                        },
                    modifier = Modifier.weight(1f),
                    validator = DropDownValidator(stringResource(R.string.congregation)),
                    focusKey = stringResource(R.string.congregation),
                    focusField = viewModel.focusField,
                    isFormSubmit = viewModel.validateForm.value,
                    isEnabled = (
                            PermissionsManager.canViewModule(Module.Users.AssignCongregation) &&
                                    (!isUpdatingLoggedInUser || currentUser?.role == UserType.ADMIN.label)
                            )
                )
                FormDropdown(
                    userOtherInfoState.wmrcGroupsList,
                    selectedOption = viewModel.otherInfo.wmrcGroup,
                    onOptionSelected = {
                        viewModel.otherInfo = viewModel.otherInfo.copy(wmrcGroup = it)
                    },
                    getLabel = { it.type ?: "" },
                    label = stringResource(R.string.wmrc_group),
                    isLoading = showWmrcListLoading.value,
                    modifier = Modifier.weight(1f),
                    validator = DropDownValidator(stringResource(R.string.wmrc_group)),
                    focusKey = stringResource(R.string.wmrc_group),
                    focusField = viewModel.focusField,
                    isFormSubmit = viewModel.validateForm.value,
                    isEnabled = (
                            PermissionsManager.canViewModule(Module.Users.AssignCongregation) &&
                                    (!isUpdatingLoggedInUser || currentUser?.role == UserType.ADMIN.label)
                            )
                )
            }

            /*
            if (PermissionsManager.canViewModule(Module.Users.Temporarydevisionaccessreadpermission)) {
                MultiSelectDropDown(
                    minHeight = 40.dp,
                    options = viewModel.tempDivisionList,
                    selectedOptions = viewModel.otherInfo.temporaryDivisionAccess,
                    onOptionSelected = { selectedItem ->
                        viewModel.otherInfo =
                            viewModel.otherInfo.copy(temporaryDivisionAccess = viewModel.otherInfo.temporaryDivisionAccess + selectedItem)
                        viewModel.updateTempDivisionList()
                    },
                    onOptionRemoved = { removedItem ->
                        viewModel.otherInfo =
                            viewModel.otherInfo.copy(temporaryDivisionAccess = viewModel.otherInfo.temporaryDivisionAccess - removedItem)
                        viewModel.updateTempDivisionList()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.division_access),
                    placeholder = "Select multi division...",
                    isLoading = showCongregationGroupsLoading.value,
                    validator = null,
                    isEnabled = PermissionsManager.canViewModule(Module.Users.Temporarydevisionaccesswritepermission)
                )
            }

*/
            if(
//                (selectedUserType == UserType.WMRC.label) ||
                (isAddingUser && currentUser?.role == UserType.ADMIN.label) ||
                (/*isUpdatingWMRCUser*/selectedUserType == UserType.WMRC.label && (currentUser?.role == UserType.ADMIN.label || currentUser?.role == UserType.WMRC.label))
                ){
                MultiSelectDropDown(
                    minHeight = 40.dp,
                    options = viewModel.divisionAccessList,
                    selectedOptions = viewModel.otherInfo.divisionAccess,
                    onOptionSelected = { selectedItem ->
                        val newItem = selectedItem.copy(cancelable = true)
                        viewModel.otherInfo =
                            viewModel.otherInfo.copy(divisionAccess = viewModel.otherInfo.divisionAccess + newItem)

                        viewModel.updateDivisionList()
                    },
                    isRemovable = { it.cancelable },
                    onOptionRemoved = { removedItem ->
                        viewModel.otherInfo =
                            viewModel.otherInfo.copy(divisionAccess = viewModel.otherInfo.divisionAccess - removedItem)
                        viewModel.updateDivisionList()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    getLabel = { it.label ?: "" },
                    label = stringResource(R.string.division_access),
                    placeholder = "Select multi division...",
                    isLoading = showDivisionAccessLoading.value,
                    isEnabled = currentUser?.role == UserType.ADMIN.label,
                    validator = null,
                )
                MultiSelectDropDown(
                    minHeight = 40.dp,
                    options = viewModel.tempDivisionAccessList,
                    selectedOptions = viewModel.otherInfo.tempDivisionAccess,
                    onOptionSelected = { selectedItem ->
                        val newItem = selectedItem.copy(cancelable = true)
                        viewModel.otherInfo =
                            viewModel.otherInfo.copy(tempDivisionAccess = viewModel.otherInfo.tempDivisionAccess + newItem)

                        viewModel.updateTempDivisionList()
                    },
                    isRemovable = { it.cancelable },
                    onOptionRemoved = { removedItem ->
                        viewModel.otherInfo =
                            viewModel.otherInfo.copy(tempDivisionAccess = viewModel.otherInfo.tempDivisionAccess - removedItem)
                        viewModel.updateTempDivisionList()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    getLabel = { it.label ?: "" },
                    label = stringResource(R.string.temporary_division_access),
                    placeholder = "Select temporary division...",
                    isLoading = showTempDivisionAccessLoading.value,
                    isEnabled = currentUser?.role == UserType.ADMIN.label,
                    validator = null,
                )
            }

            FormTextField(
                isEnabled = /*isAddingUser && */!viewModel.otherInfo.autoDeviceBilling,
                value = viewModel.otherInfo.billableDevice,
                onValueChange = {
//                    viewModel.otherInfo = viewModel.otherInfo.copy(billableDevice = it)
                    val filtered = it.filterIndexed { index, c ->
                        c.isDigit()
                    }
                    viewModel.otherInfo = viewModel.otherInfo.copy(billableDevice = filtered)
                },
                keyboardType = KeyboardType.Number,
                label = stringResource(R.string.billable_device),
                validator = null,
                isFormSubmit = viewModel.validateForm.value,
            )

            AppCheckbox(
                viewModel.otherInfo.autoDeviceBilling,
                onCheckedChange = {
                    viewModel.otherInfo = viewModel.otherInfo.copy(billableDevice = "")
                    viewModel.otherInfo = viewModel.otherInfo.copy(autoDeviceBilling = it)
                },
                "Auto Device Billing"
            )

            FormTextField(
                value = viewModel.otherInfo.note,
                onValueChange = {
                    viewModel.otherInfo = viewModel.otherInfo.copy(note = it)
                },
                label = stringResource(R.string.note),
                validator = null,
                isFormSubmit = viewModel.validateForm.value,
            )

        }
    }
}