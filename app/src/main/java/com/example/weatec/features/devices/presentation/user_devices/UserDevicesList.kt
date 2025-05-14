package com.example.weatec.features.devices.presentation.user_devices

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.weatec.R
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel
import com.example.weatec.features.devices.presentation.components.DeviceInfoCard
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UserDevicesList(devices: List<Device>, onAddClick:() -> Unit) {

    var showDialog by remember { mutableStateOf(false) }
    var deviceToDelete by remember { mutableStateOf<Device?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
    ) {

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            val users = devices
            items(users) { item ->
                DeviceInfoCard(
                    device = item,
                    rightView = {
                        Image(
                            painterResource(R.drawable.ic_trash),
                            contentDescription = null,
                            modifier = Modifier
                                .clickable(onClick = {
                                    deviceToDelete = item
                                    showDialog = true
                                }),
                        )
                    })
            }

            item {}
        }

        AppFilledButton(
            modifier = Modifier
                .fillMaxWidth(),
            text = "Add Devices"
        ) {
            onAddClick()
        }
    }

    // Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(text = "Delete Alert") },
            text = { Text("Are you sure you want to remove this device from user?") },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        UserDevicesList(listOf(
            Device("Ernest G. Martion", "Online"),
            Device("Ernest G. Martion", "Offline"),
            Device("Ernest G. Martion", "Online"),
            Device("Ernest G. Martion", "Online"),
            Device("Ernest G. Martion", "Offline"),
            Device("Ernest G. Martion", "Online"),
        )) {}
    }
}