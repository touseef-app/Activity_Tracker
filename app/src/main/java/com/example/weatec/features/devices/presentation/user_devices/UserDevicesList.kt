package com.example.weatec.features.devices.presentation.user_devices

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.components.DeviceInfoCard
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.CustomAlertDialog
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UserDevicesList(
    viewModel: UserDevicesListViewModel = hiltViewModel(),
    userId: Int,
    onAddClick: (Int) -> Unit,
    onEditDeviceClick: (Int) -> Unit = {},
) {

    val context = LocalContext.current
    val showDeleteDeviceDialog = remember { mutableStateOf(false) }
    val deviceToDelete = remember { mutableStateOf<Device?>(null) }

    LaunchedEffect(Unit) {
        Log.d("MainClass","Going to getUserDevices")
        viewModel.getUserDevices(userId)
    }
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    Log.d("MainClass","DefaultUiEvent.Loading")
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    Log.d("MainClass","DefaultUiEvent.Success")
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    Log.d("MainClass","DefaultUiEvent.SuccessWithMessage")
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is DefaultUiEvent.Error -> {
                    Log.d("MainClass","DefaultUiEvent.Error")
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                item {
                    if (viewModel.devices.value.isEmpty() && !viewModel.showLoader.value){
                        NoContentView(
                            "No Devices found",
                            icon = painterResource(R.drawable.tab_devices),
                        )
                    }
                }

                items(viewModel.devices.value) { item ->
                    Box(Modifier.clickable {
                        onEditDeviceClick(item.deviceId ?: -1)
                    }) {
                        DeviceInfoCard(
                            device = item,
                            rightView = {
                                Image(
                                    painterResource(R.drawable.ic_trash),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
                                    modifier = Modifier
                                        .clickable(onClick = {
                                            deviceToDelete.value = item
                                            showDeleteDeviceDialog.value = true
                                        }),
                                )
                            })
                    }
                }

                item {}
            }

            AppFilledButton(
                modifier = Modifier
                    .fillMaxWidth(),
                text = "Add Devices"
            ) {
                onAddClick(userId)
            }
        }
        if (viewModel.showLoader.value) {
            ProgressDialog()
        }

    }

    // Dialog
    if (showDeleteDeviceDialog.value) {
        CustomAlertDialog(
            title = "Are you sure?",
            message = "You won't be able to revert this!",
            actionTitle = "Delete",
            cancelTitle = "Cancel",
            actionColor = MaterialTheme.colorScheme.error,
            onAction = {
                showDeleteDeviceDialog.value = false
                deviceToDelete.value?.deviceId?.let{ deviceId ->
                    viewModel.deleteDevice(deviceId)
                }
            },
            onCancel = {
                showDeleteDeviceDialog.value = false
                deviceToDelete.value = null
            }
        )
    }

}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        UserDevicesList(userId = 3, onAddClick = {}) {}
    }
}