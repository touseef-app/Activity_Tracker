package com.example.weatec.features.devices.presentation.add_device_to_user

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.CustomDialog
import com.example.weatec.core.presentation.SearchTextField
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.presentation.components.DeviceInfoCard
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel
import com.example.weatec.features.devices.presentation.user_devices.UserDevicesListViewModel
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun AddDeviceToUserScreen(
    viewModel: DevicesListViewModel = hiltViewModel(),
    onCloseClick: () -> Unit
) {

    val listState = rememberLazyListState()
    val context = LocalContext.current
    val selectedDevices = remember { mutableStateListOf<Device>() }

    val searchQuery = remember { mutableStateOf("") }

    val performSearch = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        performSearch.value = true
    }

    LaunchedEffect(performSearch.value) {
        if (performSearch.value) {
            viewModel.updateFilters(
                DeviceListFilters(
                    deviceName = searchQuery.value,
                    deviceAssignment = DropdownItem(
                        label = "",
                        value = "IS_NULL"
                    ),
                    deviceStatus = "Y"
                )
            )
        }
        performSearch.value = false
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.devices.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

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
                value = searchQuery.value,
                onValueChange = { searchQuery.value = it },
                placeholder = stringResource(id = R.string.search_device),
                color = LocalColors.current.textFieldHint,
                onActionClicked = {
                    performSearch.value = true
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {}

                items(viewModel.devices.value) { item ->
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

                if (viewModel.showLoader.value && viewModel.currentPage > 1) {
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