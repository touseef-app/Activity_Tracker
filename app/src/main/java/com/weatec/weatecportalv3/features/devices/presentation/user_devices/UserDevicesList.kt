package com.weatec.weatecportalv3.features.devices.presentation.user_devices

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.presentation.components.DeviceInfoCard
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UserDevicesList(
    viewModel: UserDevicesListViewModel = hiltViewModel(),
    userId: Int,
    onAddClick: ((Int) -> Unit)?,
    onEditDeviceClick: ((Int) -> Unit)?,
) {

    val context = LocalContext.current
    val showDeleteDeviceDialog = remember { mutableStateOf(false) }
    val deviceToDelete = remember { mutableStateOf<Device?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.loadDevices(userId)
    }
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.devices.value.lastIndex) {
                viewModel.loadNextPage(userId)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {
                    item {}

                    items(viewModel.devices.value) { item ->
                        Box(Modifier.clickable(enabled = onEditDeviceClick != null, onClick = {
                            onEditDeviceClick?.invoke(item.deviceId ?: -1)
                        })) {
                            DeviceInfoCard(
                                device = item,
                                rightView = {
                                    if (onEditDeviceClick != null && PermissionsManager.canViewModule(Module.Devices.Delete)) {
                                        IconButton(
                                            onClick = {
                                                deviceToDelete.value = item
                                                showDeleteDeviceDialog.value = true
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
//                                        Image(
//                                            painterResource(R.drawable.ic_trash),
//                                            contentDescription = null,
//                                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
//                                            modifier = Modifier
//                                                .clickable(onClick = {
//                                                    deviceToDelete.value = item
//                                                    showDeleteDeviceDialog.value = true
//                                                }),
//                                        )
                                    } else null
                                })
                        }
                    }

                    item {}

                    if (viewModel.showLoader.value && viewModel.devices.value.isNotEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = dimensionResource(R.dimen.padding_between_content)),
                                contentAlignment = Alignment.Center
                            ) {
                                Loader()
                            }
                        }
                    }
                }

                if (viewModel.devices.value.isEmpty() && !viewModel.showLoader.value) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        NoContentView(
                            "No Devices found",
                            icon = painterResource(R.drawable.tab_devices),
                        )
                    }
                }
            }

            if (onAddClick != null) {
                AppFilledButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = "Add Devices"
                ) {
                    onAddClick(userId)
                }
            }
        }

        if (viewModel.showLoader.value && viewModel.devices.value.isEmpty()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(Unit) {}
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Loader()
            }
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
                deviceToDelete.value?.deviceId?.let { deviceId ->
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