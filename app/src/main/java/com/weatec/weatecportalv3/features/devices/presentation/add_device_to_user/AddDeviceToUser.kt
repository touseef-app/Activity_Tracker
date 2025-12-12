package com.weatec.weatecportalv3.features.devices.presentation.add_device_to_user

import android.R.attr.value
import android.widget.Toast

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.AppCheckbox
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.SearchTextField
import com.weatec.weatecportalv3.core.utils.getStatusBarHeight
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.data.DeviceListFilters
import com.weatec.weatecportalv3.core.data.DropdownItem
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.features.devices.presentation.components.DeviceInfoCard
import com.weatec.weatecportalv3.features.devices.presentation.devices_list.DeviceType
import com.weatec.weatecportalv3.features.devices.presentation.devices_list.DevicesListViewModel
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.devices.presentation.devices_filter_screen.DevicesFilterState
import com.weatec.weatecportalv3.features.devices.presentation.devices_filter_screen.DevicesFilterViewModel
import okio.`-DeprecatedOkio`.source

@Composable
fun AddDeviceToUserScreen(
    viewModel: DevicesListViewModel = hiltViewModel(),
    filtersViewModel: DevicesFilterViewModel = hiltViewModel(),
    userId: Int? = null,
    onCloseClick: () -> Unit
) {

    val listState = rememberLazyListState()
    val context = LocalContext.current
    val selectedDevice = remember { mutableStateOf<Device?>(null) }
    val selectedDeviceType = remember { mutableStateOf<DeviceType?>(null) }
    val showDialog = remember { mutableStateOf(false) }

    val filtersState by filtersViewModel.filtersState.collectAsState()
    val filters = remember {
        mutableStateOf(
            DeviceListFilters(
                deviceAssignment = DropdownItem(
                    label = "",
                    value = "IS_NULL"
                ),
                deviceStatus = "Y"
            )
        )
    }
    val performSearch = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        performSearch.value = true
    }

    LaunchedEffect(Unit) {
        viewModel.addDeviceUiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    onCloseClick()
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(performSearch.value) {
        if (performSearch.value) {
            viewModel.updateFilters(
                filters.value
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

    if (viewModel.showLoader.value && viewModel.devices.value.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = getStatusBarHeight())
            .padding(WindowInsets.ime.asPaddingValues()),
    ) {
        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onCloseClick,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_cross),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    stringResource(R.string.select_devices_for_user),
                    modifier = Modifier.fillMaxWidth(),
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.platformsList,
                    selectedOption = filters.value.devicePlatform,
                    onOptionSelected = { filters.value = filters.value.copy(devicePlatform = it) },
                    getLabel = { it.label },
                    label = stringResource(R.string.device_platform) + ":",
                    placeholder = if (filters.value.devicePlatform == null) "Select..." else "",
                    showClearButton = filters.value.devicePlatform != null,
                    onClearDropDown = { filters.value = filters.value.copy(devicePlatform = null) },
                    validator = null,
                )
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.sourcesList,
                    selectedOption = filters.value.deviceSource,
                    onOptionSelected = { filters.value = filters.value.copy(deviceSource = it) },
                    getLabel = { it.label },
                    label = stringResource(R.string.device_source) + ":",
                    placeholder = if (filters.value.deviceSource == null) "Select..." else "",
                    showClearButton = filters.value.deviceSource != null,
                    onClearDropDown = { filters.value = filters.value.copy(deviceSource = null) },
                    validator = null,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                FormDropdown(
                    modifier = Modifier.weight(1f),
                    options = filtersState.devicesList,
                    selectedOption = filters.value.deviceType,
                    onOptionSelected = { filters.value = filters.value.copy(deviceType = it) },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.device_type) + ":",
                    placeholder = if (filters.value.deviceType == null) "Select..." else "",
                    showClearButton = filters.value.deviceType != null,
                    onClearDropDown = { filters.value = filters.value.copy(deviceType = null) },
                    validator = null,
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = filters.value.globalSearch ?: "",
                    onValueChange = { filters.value = filters.value.copy(globalSearch = it) },
                    placeholder = stringResource(id = R.string.search_device),
                    label = stringResource(R.string.search) + ":",
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                val badge = filters.value.appliedFiltersCount()
                if (badge > 1) {
                    AppOutlinedFilledButton(
                        text = "Clear",
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        filters.value = filters.value.copy(
                            globalSearch = null,
                            deviceType = null,
                            deviceSource = null,
                            devicePlatform = null
                        )
                        performSearch.value = true
                    }
                }
                AppFilledButton(
                    modifier = Modifier
                        .weight(1f),
                    stringResource(R.string.search),
                ) {
                    performSearch.value = true
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {}

                items(viewModel.devices.value) { item ->
                    val isSelected = (item == selectedDevice.value)
                    DeviceInfoCard(
                        modifier = Modifier.clickable(onClick = {
                            if (isSelected) {
                                selectedDevice.value = null
                            } else {
                                selectedDevice.value = item
                            }
                        }),
                        isAddingDeviceToUser = true,
                        device = item,
                        rightView = {
                            AppCheckbox(
                                isSelected,
                                onCheckedChange = {
                                    if (isSelected) {
                                        selectedDevice.value = null
                                    } else {
                                        selectedDevice.value = item
                                    }
                                })
                        }
                    )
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

            if (selectedDevice.value != null) {
                Row(
//                modifier = Modifier.padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
//                AppOutlinedFilledButton(
//                    text = stringResource(R.string.cancel),
//                    modifier = Modifier
//                        .weight(1f)
//                ) {
//                    onCloseClick()
//                }

                    AppFilledButton(
                        modifier = Modifier
                            .weight(1f),
                        stringResource(R.string.ok),
                    ) {
                        if (selectedDevice.value == null) {
                            Toast.makeText(
                                context,
                                "Please select a device first",
                                Toast.LENGTH_SHORT
                            )
                                .show()
                            return@AppFilledButton
                        }
                        showDialog.value = true
//                    viewModel.addDeviceToUser(userId = userId ?: 0, deviceId = selectedDevice.value?.deviceId ?: 0, categoryNumber = "2")
                    }
                }
            }
        }
    }
    DeviceTypeSelectorDialog(
        showDialog = showDialog.value,
        selectedOption = selectedDeviceType.value,
        onDeviceTypeChange = { selectedDeviceType.value = it },
        onDismiss = { showDialog.value = false },
        onConfirm = {
            showDialog.value = false
            viewModel.addDeviceToUser(
                userId = userId ?: 0,
                deviceId = selectedDevice.value?.deviceId ?: 0,
                categoryNumber = "2"
            )
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceTypeSelectorDialog(
    showDialog: Boolean,
    selectedOption: DeviceType?,
    onDeviceTypeChange: (DeviceType) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    actionColor: Color = MaterialTheme.colorScheme.primary,
) {
    if (showDialog) {

        Dialog(
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = onDismiss
        ) {
            Column(
                modifier = Modifier
                    .padding(
                        start = dimensionResource(R.dimen.padding_5),
                        end = dimensionResource(R.dimen.padding_5),
                        bottom = dimensionResource(R.dimen.padding_20),
                        top = dimensionResource(R.dimen.padding_10),
                    )
                    .background(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.padding_20)),
                        color = MaterialTheme.colorScheme.surface
                    )
                    .padding(
                        start = dimensionResource(R.dimen.padding_20),
                        end = dimensionResource(R.dimen.padding_20),
                        top = dimensionResource(R.dimen.padding_20),
                        bottom = dimensionResource(R.dimen.padding_30),
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {


                Text(
                    text = "Select the devices you wish to add to this user and click OK.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.W800
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_30)))

                FlowRow {

                    DeviceType.entries.forEach { type ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            RadioButton(
                                selected = selectedOption == type,
                                onClick = { onDeviceTypeChange(type) }
                            )
                            Text(
                                text = type.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dialogue_text_top_padding)))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
                    AppOutlinedFilledButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        text = "Cancel",
                        contentPadding = PaddingValues(0.dp),
                        onClick = { onDismiss() }
                    )
                    AppFilledButton(
                        modifier = Modifier
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = actionColor
                        ),
                        contentPadding = PaddingValues(horizontal = 5.dp),
                        text = "Assign device to user",
                        onClick = {
                            if (selectedOption != null) {
                                onConfirm()
                            }
                        }
                    )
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