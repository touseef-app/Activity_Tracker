package com.example.weatec.features.devices.presentation.AddDeviceToUser

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.SearchTextField
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.components.DeviceInfoCard
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun AddDeviceToUserScreen(onCloseClick: () -> Unit) {


    val context = LocalContext.current
    val selectedDevices = remember { mutableStateListOf<Device>() }

    val devices = listOf(
        Device("Ernest G. 1", "Online"),
        Device("Ernest G. 2", "Offline"),
        Device("Ernest G. 3", "Online"),
        Device("Ernest G. 4", "Online"),
    )


    CustomDialog(
        dialogTitle = stringResource(R.string.select_devices_for_user),
        primaryButtonTitle = stringResource(R.string.ok),
        secondaryButtonTitle = stringResource(R.string.cancel),
        onPrimaryClick = {
            onCloseClick()
        },
        onSecondaryClick = {
            onCloseClick()
        },
        onCloseClick = onCloseClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {

            SearchTextField(
                value  = "",
                onValueChange =  {  },
                placeholder = stringResource(id = R.string.search_device),
                color = LocalColors.current.textFieldHint
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {}

                items(devices) { item ->
                    val isSelected = (item in selectedDevices)
                    DeviceInfoCard(
                        modifier = Modifier.clickable(onClick = {
                            if (item in selectedDevices) {
                                selectedDevices.remove(item)
                            } else {
                                selectedDevices.add(item)
                            }
                        }),
                        device = item,
                        rightView = {
                            AppCheckbox(
                                isSelected,
                                onCheckedChange = {
                                    if (item in selectedDevices) {
                                        selectedDevices.remove(item)
                                    } else {
                                        selectedDevices.add(item)
                                    }
                                })
                        }
                    )
                }

                item {}
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        AddDeviceToUserScreen(onCloseClick = {})
    }
}