package com.example.weatec.features.devices.presentation.add_device_to_user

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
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
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.AppCheckbox
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.SearchTextField
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.data.DeviceListFilters
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.presentation.components.DeviceInfoCard
import com.example.weatec.features.devices.presentation.devices_list.DeviceType
import com.example.weatec.features.devices.presentation.devices_list.DevicesListViewModel
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.utils.NotEmptyValidator

@Composable
fun AddDeviceToUserScreen(
    viewModel: DevicesListViewModel = hiltViewModel(),
    userId: Int? = null,
    onCloseClick: () -> Unit
) {

    val listState = rememberLazyListState()
    val context = LocalContext.current
    val selectedDevice = remember { mutableStateOf<Device?>(null) }
    val selectedDeviceType = remember { mutableStateOf<DeviceType?>(null) }
    val showDialog = remember { mutableStateOf(false) }

    val searchQuery = remember { mutableStateOf("") }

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
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
        }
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
                    val isSelected = (item == selectedDevice.value)
                    DeviceInfoCard(
                        modifier = Modifier.clickable(onClick = {
                            if (isSelected) {
                                selectedDevice.value = null
                            } else {
                                selectedDevice.value = item
                            }
                        }),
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

            Row(
//                modifier = Modifier.padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                AppOutlinedFilledButton(
                    text = stringResource(R.string.cancel),
                    modifier = Modifier
                        .weight(1f)
                ) {
                    onCloseClick()
                }

                AppFilledButton(
                    modifier = Modifier
                        .weight(1f),
                    stringResource(R.string.ok),
                ) {
                    if(selectedDevice.value == null){
                        Toast.makeText(context, "Please select a device first", Toast.LENGTH_SHORT).show()
                        return@AppFilledButton
                    }
                    showDialog.value = true
//                    viewModel.addDeviceToUser(userId = userId ?: 0, deviceId = selectedDevice.value?.deviceId ?: 0, categoryNumber = "2")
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
            viewModel.addDeviceToUser(userId = userId ?: 0, deviceId = selectedDevice.value?.deviceId ?: 0, categoryNumber = "2")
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

                    DeviceType.entries.forEach{ type ->
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 10.dp)) {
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
                            if (selectedOption != null){
                                onConfirm()
                            }
                        }
                    )
                }
            }
        }

        /*AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Select Device Type") },
            text = {
                Column {
                    FlowRow(*//*verticalAlignment = Alignment.CenterVertically*//*) {

                        DeviceType.entries.forEach{ type ->
                            Row(Modifier.padding(end = 10.dp)) {
                                RadioButton(
                                    selected = selectedOption == type,
                                    onClick = { onDeviceTypeChange(type) }
                                )
                                Text(type.displayName)
                            }
                        }

                    }
                }
            },
            confirmButton = {
                AppOutlinedFilledButton(
                    modifier = Modifier
//                        .weight(1f)
                        .height(40.dp),
                    text = "Assign device to user",
                    contentPadding = PaddingValues(0.dp),
                    onClick = { onDismiss() }
                )
            },
            dismissButton = {
                AppOutlinedFilledButton(
                    modifier = Modifier
//                        .weight(1f)
                        .height(40.dp),
                    text = "Cancel",
                    contentPadding = PaddingValues(0.dp),
                    onClick = { onDismiss() }
                )
            }
        )*/
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        AddDeviceToUserScreen(onCloseClick = {})
    }
}