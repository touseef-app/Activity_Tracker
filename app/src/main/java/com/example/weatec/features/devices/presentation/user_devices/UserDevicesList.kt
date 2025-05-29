package com.example.weatec.features.devices.presentation.user_devices

import android.R.id.message
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel
import com.example.weatec.features.devices.presentation.components.DeviceInfoCard
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun UserDevicesList(
    viewModel: UserDevicesListViewModel = hiltViewModel(),
    userId: Int,
    onAddClick: () -> Unit
) {

    var showDialog by remember { mutableStateOf(false) }
    var deviceToDelete by remember { mutableStateOf<Device?>(null) }

    LaunchedEffect(Unit) {
        viewModel.getUserDevices(userId)
    }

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

            items(viewModel.devices.value) { item ->
                DeviceInfoCard(
                    device = item,
                    rightView = {
                        Image(
                            painterResource(R.drawable.ic_trash),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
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
        CustomAlertDialog(
            title =  "Delete Alert",
            message = "Are you sure you want to remove this device from user?",
            actionTitle = "Yes",
            actionColor = MaterialTheme.colorScheme.error,
            cancelTitle = "Cancel",
            onAction = {
                showDialog = false
            },
            onCancel = {
                showDialog = false
            }
        )
    }

}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        UserDevicesList(userId = 3) {}
    }
}