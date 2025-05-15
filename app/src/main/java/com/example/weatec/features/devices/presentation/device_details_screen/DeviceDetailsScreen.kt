package com.example.weatec.features.devices.presentation.device_details_screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.AppSwitch
import com.example.weatec.core.presentation.AppTextField
import com.example.weatec.core.presentation.ColorType
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.DatePickerTextField
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.IconAndTextRow
//import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.devices.data.Device
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun DeviceDetailsScreen(
    onBackClick: () -> Unit = {},
) {
    val device = Device()
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.device_details), onLeftClick = {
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
                IconAndTextRow(
                    modifier = Modifier,
                    text = device.status.uppercase(),
                    icon = painterResource(R.drawable.ic_info),
                    textStyle = TextStyle(
                        color = if (device.status == "Online") ColorType.Green.text else MaterialTheme.colorScheme.error
                    )
                )
            }
        })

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

                    Row(
                        modifier = Modifier
                            .padding(dimensionResource(R.dimen.padding_cards_content))
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            IconAndTextRow(text = "Earnest", icon = painterResource(R.drawable.ic_name))
                        }

                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            IconAndTextRow(text = "Earnest", icon = painterResource(R.drawable.ic_name))
                        }

                    }
                }
            }

            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    IconAndTextRow(text = device.deviceId ?:"", icon = painterResource(R.drawable.comment_id))
                }
            }

            item {
                DetailsForm(device)
            }

            item {
                AppCheckbox(
                    checked = false,
                    onCheckedChange = {},
                    label = "Subscription Reminder",
                    colors = CheckboxDefaults.colors(
                        checkedColor = LocalColors.current.textFieldHint,
                        uncheckedColor = LocalColors.current.textFieldHint,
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
                            "Note",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = LocalColors.current.textFieldHint
                            )
                        )
                        val check = remember { mutableStateOf(false) }
                        AppSwitch(
                            checked = check.value,
                            onCheckedChange = { check.value = it },
                            label = "Active"
                        )
                    }

                    val notes = remember { mutableStateOf(device.notes) }
                    AppTextField(
                        notes.value ?:"",
                        { notes.value = it },
                        height = 190.dp,
                        multiLine = true,
                        borderColor = LocalColors.current.textFieldHint,
                        textStyle = TextStyle(
                            fontSize = 12.sp,
                            color = LocalColors.current.textFieldHint
                        ),
                    )
                }
            }

            item {
                AppOutlinedFilledButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Go to Usage"
                ) { }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
                    AppOutlinedFilledButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.unassign)
                    ) { }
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
                    ) { }
                }
            }

            item {
                AppFilledButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.save)
                ) { }
            }

            item {}
        }

    }

}

@Composable
private fun DetailsForm(device: Device) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                modifier = Modifier.weight(1f),
                value = device.source ?:"",
                onValueChange = { },
                label = stringResource(R.string.device_source) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = device.platform ?:"",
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
                value = device.osVersion ?:"",
                onValueChange = { },
                label = stringResource(R.string.os_version) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = device.eaVersion ?:"",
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
                value = "2234",
                onValueChange = { },
                label = stringResource(R.string.total_incidents) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = "22955",
                onValueChange = { },
                label = stringResource(R.string.total_usage) + ":",
                isEnabled = false
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                modifier = Modifier.weight(1f),
                value = device.type ?:"",
                onValueChange = { },
                label = stringResource(R.string.device_type) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = "",
                onValueChange = { },
                label = stringResource(R.string.mdm_device_id) + ":",
                isEnabled = false
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            FormTextField(
                modifier = Modifier.weight(1f),
                value = "180.0",
                onValueChange = { },
                label = stringResource(R.string.alarm_threshould) + ":",
                isEnabled = false
            )

            FormTextField(
                modifier = Modifier.weight(1f),
                value = "180.0",
                onValueChange = { },
                label = stringResource(R.string.previous_alarm_threshould) + ":",
                isEnabled = false
            )
        }

        FormTextField(
            value = device.subscription ?:"",
            onValueChange = { },
            label = stringResource(R.string.subscription_name) + ":",
            isEnabled = false
        )

        FormTextField(
            value = device.email ?:"",
            onValueChange = { },
            label = stringResource(R.string.subscription_email) + ":",
            isEnabled = false
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = "21-05-2025",
                onValueChange = { },
                label = stringResource(R.string.created_date) + ":",
            )

            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = "21-05-2025",
                onValueChange = { },
                label = stringResource(R.string.assigned_date) + ":",
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = "21-05-2025",
                onValueChange = { },
                label = stringResource(R.string.last_incident) + ":",
            )

            DatePickerTextField(
                modifier = Modifier.weight(1f),
                value = "21-05-2025",
                onValueChange = { },
                label = stringResource(R.string.last_usage) + ":",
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