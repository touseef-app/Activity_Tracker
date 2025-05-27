package com.example.weatec.features.devices.presentation.device_details_screen

import android.R.attr.value
import android.text.TextUtils.isEmpty
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.AppSwitch
import com.example.weatec.core.presentation.AppTextButton
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.ColorType
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.IconAndTextRow
//import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceType
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest
import nl.qrfit.qrfit.composeViews.Loader

data object DeviceDeleted : UiEvent
data class SuccessWithMessage(val message: String) : UiEvent

@Composable
fun DeviceDetailsScreen(
    viewModel: DeviceDetailsScreenViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onGoToUsageClick: (Device) -> Unit = {},
    onDeleteDevice: (Device) -> Unit = {}
) {
    val context = LocalContext.current
    var showLoader by remember { mutableStateOf(false) }
    var showUnAssignDialog = remember { mutableStateOf(false) }
    var showDeleteDialog = remember { mutableStateOf(false) }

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

                is SuccessWithMessage -> {
                    showLoader = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DeviceDeleted -> {
                    onDeleteDevice(viewModel.device.value)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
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
                    IconAndTextRow(
                        modifier = Modifier,
                        text = viewModel.device.value.status.uppercase(),
                        icon = painterResource(R.drawable.ic_info),
                        textStyle = TextStyle(
                            color = if (viewModel.device.value.status == "Online") ColorType.Green.text else MaterialTheme.colorScheme.error
                        )
                    )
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

                            IconAndTextRow(
                                modifier = Modifier,
                                text = viewModel.device.value.deviceTx ?: "",
                                icon = painterResource(R.drawable.comment_id)
                            )
                        }
                    }
                }

                item {
                    DetailsForm(viewModel)
                }


                item {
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
                                )
                            )
                            AppSwitch(
                                checked = viewModel.ignoreNotes.value,
                                onCheckedChange = { viewModel.ignoreNotes.value = it },
                                label = if (viewModel.ignoreNotes.value) "Active" else "Ignored"
                            )
                        }

                        AppTextField(
                            viewModel.notes.value,
                            { viewModel.notes.value = it },
                            height = 190.dp,
                            multiLine = true,
                            borderColor = LocalColors.current.textFieldHint,
                            textStyle = TextStyle(
                                fontSize = 12.sp, color = LocalColors.current.textFieldHint
                            ),
                        )
                    }
                }

                item {
                    AppOutlinedFilledButton(
                        modifier = Modifier.fillMaxWidth(), text = "Go to Usage"
                    ) {
                        onGoToUsageClick(viewModel.device.value)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                    ) {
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
                    }
                }

                item {
                    AppFilledButton(
                        modifier = Modifier.fillMaxWidth(), text = stringResource(R.string.save)
                    ) {
                        viewModel.updateDevice()
                    }
                }

                item {}

            }

        }
    }

    if (showLoader) {
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .clickable(
//                    onClick = {}, indication = null,
//                    interactionSource = remember { MutableInteractionSource() }),
//            contentAlignment = Alignment.Center
//        ) {
//            Loader()
//        }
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
                onOptionSelected = { viewModel.deviceType.value = it },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.device_type) + ":",
                placeholder = if (viewModel.deviceType.value == null) "Select..." else "",
                showClearButton = viewModel.deviceType.value != null,
                onClearDropDown = { viewModel.deviceType.value = null },
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.mdmDeviceId.value ?: "",
                onValueChange = { viewModel.mdmDeviceId.value = it },
                label = stringResource(R.string.mdm_device_id) + ":",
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
                label = stringResource(R.string.alarm_threshould) + ":",
                keyboardType = KeyboardType.Number
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = viewModel.prevAlarmThreshould.value ?: "",
                onValueChange = {
                    viewModel.prevAlarmThreshould.value = if (it.isEmpty()) null else it
                },
                label = stringResource(R.string.previous_alarm_threshould) + ":",
                keyboardType = KeyboardType.Number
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