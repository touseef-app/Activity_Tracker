package com.weatec.weatecportalv3.features.my_account.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.features.devices.data.Device
import com.weatec.weatecportalv3.features.devices.presentation.user_devices.UserDevicesListViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MyDevicesList(
    viewModel: UserDevicesListViewModel = hiltViewModel(),
) {
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.loadDevices(AppState.currentUser.value?.userId ?: -1)
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.devices.value.lastIndex) {
                viewModel.loadNextPage(AppState.currentUser.value?.userId ?: -1)
            }
        }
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
//                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
//                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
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
                        DeviceInfoCard(device = item)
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

}

@Composable
private fun DeviceInfoCard(
    modifier: Modifier = Modifier,
    device: Device,
    rightView: (@Composable () -> Unit)? = null
) {
    CustomElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = device.name ?: "", icon = null, rightView = rightView,
                border = SideBorder.BOTTOM
            )

            FlowRow(
                maxItemsInEachRow = 2,
            ) {
//                device.subscription?.let {
//                    IconAndTextRow(
//                        modifier = Modifier.weight(1f),
//                        text = it,
//                        icon = painterResource(R.drawable.ic_device_subscription),
//                    )
//                }
//                device.deviceTx?.let {
//                    IconAndTextRow(
//                        modifier = Modifier.weight(1f),
//                        text = it,
//                        icon = painterResource(R.drawable.ic_device_code),
//                    )
//                }

                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.status,
                    icon = painterResource(R.drawable.ic_device_online),
                )
//                device.deviceTypeName?.let {
//                    IconAndTextRow(
//                        modifier = Modifier.weight(1f),
//                        text = it,
//                        icon = painterResource(R.drawable.ic_device_type),
//                    )
//                }
                device.platform?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_platform),
                    )
                }
                device.source?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_organization),
                    )
                }
//                IconAndTextRow(
//                    modifier = Modifier.weight(1f),
//                    text = device.activeState,
//                    icon = painterResource(R.drawable.ic_device_state),
//                )
                device.notes?.let {
                    IconAndTextRow(
                        modifier = Modifier.weight(1f),
                        text = it,
                        icon = painterResource(R.drawable.ic_device_notes),
                    )
                }
            }
        }
    }
}