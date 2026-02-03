package com.weatec.weatecportalv3.features.devices.presentation.device_details_screen

//import com.example.weatec.core.presentation.IconWithText

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.AppSwitch
import com.weatec.weatecportalv3.core.presentation.AppTextField
import com.weatec.weatecportalv3.core.presentation.ColorType
import com.weatec.weatecportalv3.core.presentation.ColoredLabel
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator

import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceType
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DeviceDetailsScreen(
    viewModel: DeviceDetailsScreenViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onGoToUsageClick: (Device) -> Unit = {},
    onDeviceDelete: (Device) -> Unit = {},
    onDeviceUpdate: () -> Unit = {}
) {
    val context = LocalContext.current
    var showLoader by remember { mutableStateOf(false) }
    val showUnAssignDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> showLoader = true

                is DefaultUiEvent.Success -> {
                    showLoader = false
                }

                is DefaultUiEvent.Error -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onDeviceUpdate()
                }

                is DefaultUiEvent.RecordDeleted -> {
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    onDeviceDelete(viewModel.device.value)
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

        NavBar(stringResource(id = R.string.device_details), onLeftClick = {
            onBackClick()
        }, rightView = {
            if (viewModel.device.value.deviceId != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    if (PermissionsManager.canViewModule(Module.Devices.Delete)) {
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
            }
        })
        if (viewModel.device.value.deviceId != null) {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                item {}

                item {
                    CustomElevatedCard(
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .padding(dimensionResource(R.dimen.padding_cards_content))
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                            ) {

                                IconAndTextRow(
                                    modifier = Modifier.weight(1f),
                                    text = viewModel.device.value.name ?: "",
                                    icon = painterResource(R.drawable.tab_devices)
                                )

                                IconAndTextRow(
                                    modifier = Modifier.weight(1f),
                                    text = viewModel.device.value.userName ?: "",
                                    icon = painterResource(R.drawable.ic_name)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                            ) {
                                IconAndTextRow(
                                    modifier = Modifier.weight(1f),
                                    text = viewModel.device.value.deviceTx ?: "",
                                    icon = painterResource(R.drawable.comment_id)
                                )
                                IconAndTextRow(
                                    modifier = Modifier.weight(1f),
                                    text = viewModel.device.value.status.uppercase(),
                                    icon = painterResource(R.drawable.ic_info),
                                    textStyle = TextStyle(
                                        color = if (viewModel.device.value.status == "Online") ColorType.Green.text else MaterialTheme.colorScheme.error
                                    )
                                )
                            }
                        }
                    }
                }

                if (viewModel.device.value.inactiveByEaNr == 3) {
                    item {
                        ColoredLabel(
                            "InActive by EA",
                            ColorType.Red,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    DetailsForm(viewModel)
                }


                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppCheckbox(
                            checked = viewModel.subscriptionReminder.value,
                            onCheckedChange = { viewModel.subscriptionReminder.value = it },
                            label = "Subscription Reminder",
                            colors = CheckboxDefaults.colors(
                                uncheckedColor = LocalColors.current.textFieldHint,
                                checkmarkColor = Color.White
                            ),
                            labelStyle = TextStyle(
                                color = LocalColors.current.textFieldHint
                            )
                        )
                        AppOutlinedFilledButton(
                            modifier = Modifier.height(30.dp), text = "Go to Usage",
                            contentPadding = PaddingValues(vertical = 0.dp, horizontal = 4.dp),
                            textStyle = TextStyle(fontSize = 12.sp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary,
                            ),
                        ) {
                            onGoToUsageClick(viewModel.device.value)
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Note", style = MaterialTheme.typography.bodySmall.copy(
                                    color = LocalColors.current.textFieldHint
                                ),
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                            if (PermissionsManager.canViewModule(Module.Devices.Ignore)) {
                                AppSwitch(
                                    checked = viewModel.ignoreNotes.value,
                                    onCheckedChange = { viewModel.ignoreNotes.value = it },
                                    label = if (viewModel.ignoreNotes.value) "Active" else "Ignored"
                                )
                            }
                        }

                        AppTextField(
                            viewModel.notes.value,
                            { viewModel.notes.value = it },
                            height = 80.dp,
                            multiLine = true,
                            borderColor = LocalColors.current.textFieldHint,
                            textStyle = TextStyle(
                                fontSize = 12.sp, color = LocalColors.current.textFieldHint
                            ),
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                    ) {
                        if (PermissionsManager.canViewModule(Module.Devices.DevicesUnassignedUpdate)) {
                            AppOutlinedFilledButton(
                                modifier = Modifier.weight(1f),
                                text = stringResource(R.string.unassign),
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
                            ) { showUnAssignDialog.value = true }
                        }
                        if (PermissionsManager.canViewModule(Module.Devices.Update)) {
                            AppFilledButton(
                                modifier = Modifier.weight(1f), text = stringResource(R.string.save)
                            ) {
                                viewModel.updateDevice()
                            }
                        }
                    }
                }

                item {}

            }

        }
    }

    if (showLoader) {
        ProgressDialog()
    }

    if (showUnAssignDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Unassign",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showUnAssignDialog.value = false
                viewModel.unAssignDevice()
            },
            onCancel = {
                showUnAssignDialog.value = false
            }
        )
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
                viewModel.deleteDevice()
            },
            onCancel = {
                showDeleteDialog.value = false
            }
        )
    }

}

@Composable
private fun DetailsForm(viewModel: DeviceDetailsScreenViewModel) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {

        FormTextField(
            value = viewModel.device.value.subscription ?: "",
            onValueChange = { },
            label = stringResource(R.string.subscription_name) + ":",
            isEnabled = false
        )

        FormTextField(
            value = viewModel.device.value.email ?: "",
            onValueChange = { },
            label = stringResource(R.string.subscription_email) + ":",
            isEnabled = false
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.source ?: "",
                onValueChange = { },
                label = stringResource(R.string.device_source) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.platform ?: "",
                onValueChange = { },
                label = stringResource(R.string.device_platform) + ":",
                isEnabled = false
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.osVersion ?: "",
                onValueChange = { },
                label = stringResource(R.string.os_version) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.eaVersion ?: "",
                onValueChange = { },
                label = stringResource(R.string.ea_version) + ":",
                isEnabled = false
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.totalIncidents ?: "",
                onValueChange = { },
                label = stringResource(R.string.total_incidents) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.totalEvents ?: "",
                onValueChange = { },
                label = stringResource(R.string.total_usage) + ":",
                isEnabled = false
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {


            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.lastIncidentDate ?: "",
                onValueChange = { },
                label = stringResource(R.string.last_incident) + ":",
                isEnabled = false,
                inputFormat = "yyyy-MM-dd HH:mm:ss",
                displayFormat = "dd/MM/yyyy HH:mm"
            )

            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.lastUsageDate ?: "",
                onValueChange = { },
                label = stringResource(R.string.last_usage) + ":",
                isEnabled = false,
                inputFormat = "yyyy-MM-dd HH:mm:ss",
                displayFormat = "dd/MM/yyyy HH:mm"
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.createdDate ?: "",
                onValueChange = { },
                label = stringResource(R.string.created_date) + ":",
                isEnabled = false,
                inputFormat = "yyyy-MM-dd HH:mm:ss",
                displayFormat = "dd/MM/yyyy HH:mm"
            )

            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.device.value.assignedDate ?: "",
                onValueChange = { },
                label = stringResource(R.string.assigned_date) + ":",
                isEnabled = false,
                inputFormat = "yyyy-MM-dd HH:mm:ss",
                displayFormat = "dd/MM/yyyy HH:mm"
            )
        }



        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FormDropdown<DeviceType>(
                modifier = Modifier.weight(1f),
                options = viewModel.deviceTypes.value,
                selectedOption = viewModel.deviceType.value,
                onOptionSelected = {
                    viewModel.deviceType.value = it
                    viewModel.mdmDeviceIdError.value = null
                },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.device_type) + ":",
                placeholder = if (viewModel.deviceType.value == null) "Select..." else "",
                showClearButton = viewModel.deviceType.value != null,
                onClearDropDown = { viewModel.deviceType.value = null },
                validator = null,
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.mdmDeviceId.value ?: "",
                onValueChange = {
                    viewModel.mdmDeviceId.value = it
                    viewModel.mdmDeviceIdError.value = null
                },
                label = stringResource(R.string.mdm_device_id) + ":",
                staticErrorMessage = viewModel.mdmDeviceIdError.value
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.alarmThreshould.value ?: "",
                onValueChange = {
                    viewModel.alarmThreshould.value = if (it.isEmpty()) null else it
                },
                label = stringResource(R.string.alarm_threshold) + ":",
                keyboardType = KeyboardType.Number
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.prevAlarmThreshould.value ?: "",
                onValueChange = {
                    viewModel.prevAlarmThreshould.value = if (it.isEmpty()) null else it
                },
                label = stringResource(R.string.previous_alarm_threshold) + ":",
                keyboardType = KeyboardType.Number,
                isEnabled = false
            )
        }

    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        DeviceDetailsScreen()

    }
}