package com.example.weatec.features.devices.presentation.devices_list

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.ColorType
import com.example.weatec.core.presentation.ColoredLabel
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.devices.presentation.devices_filter_screen.DevicesFilterViewModel
import com.example.weatec.features.drawer.DrawerController
import com.example.weatec.features.drawer.LocalDrawerController
import com.example.weatec.features.usage_record.data.UsageRecordListFilters
import com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen.UsageRecordFilterViewModel
import com.example.weatec.ui.theme.GreenBg
import com.example.weatec.ui.theme.GreenText
import com.example.weatec.ui.theme.OrangeBg
import com.example.weatec.ui.theme.OrangeText
import com.example.weatec.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun DevicesListScreen(
    viewModel: DevicesListViewModel = hiltViewModel(),
    filtersViewModel: DevicesFilterViewModel,
    onFilterClick: () -> Unit,
    onDeviceClick: (Device) -> Unit
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val filtersState by filtersViewModel.filtersState.collectAsState()

    LaunchedEffect(filtersState) {
        if (!filtersState.sourcesList.isEmpty() && viewModel.selectedFilters.value == null) {
            viewModel.presetFilters(filtersState.sourcesList, filtersState.deviceAssignments)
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

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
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

    if (viewModel.showLoader.value && viewModel.currentPage == 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.devices.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No Devices found",
            icon = painterResource(R.drawable.tab_devices),
            actionTitle = "Reset Filters",
            onRetry =  {
                viewModel.presetFilters(filtersState.sourcesList, filtersState.deviceAssignments)
            }
        )
    }


    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.devices
            ), leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                drawerController.open()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    val badge = viewModel.selectedFilters.value?.appliedFiltersCount() ?: 0
                    BadgedBox(
                        badge = {
                            if (badge > 0) {
                                Badge(
                                    containerColor = Color.Red, contentColor = Color.White
                                ) {
                                    Text("$badge")
                                }
                            }
                        }) {
                        IconButton(
                            {
                                onFilterClick()
                            }, modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_filter), contentDescription = null
                            )
                        }
                    }
                }
            })

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            val users = viewModel.devices.value
            items(users) { item ->
                DeviceInfoCard(item) {
                    onDeviceClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }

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

@Composable
private fun DeviceInfoCard(device: Device, onClick: () -> Unit) {
    val textColor = if (device.status == "Online") GreenText else OrangeText
    val bgColor = if (device.status == "Online") GreenBg else OrangeBg
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp, horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = device.name ?: "N/A", icon = null, rightView = {
                    ColoredLabel(
                        device.status,
                        textColor,
                        bgColor
                    )
                }, border = SideBorder.BOTTOM
            )

            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.subscription ?: "N/A",
                    icon = painterResource(R.drawable.ic_device_subscription),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.eaVersion ?: "N/A",
                    icon = painterResource(R.drawable.ic_device_version),
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.platform ?: "N/A",
                    icon = painterResource(R.drawable.ic_device_platform),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.type ?: "N/A",
                    icon = painterResource(R.drawable.ic_device_type),
                )
            }
            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.source ?: "N/A",
                    icon = painterResource(R.drawable.ic_device_organization),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.email ?: "N/A",
                    icon = painterResource(R.drawable.ic_email),
                )
            }

        }
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }
    WeatecTheme {
        CompositionLocalProvider(LocalDrawerController provides drawerController) {
            DevicesListScreen(filtersViewModel = hiltViewModel(), onFilterClick = {}, onDeviceClick = {})
        }
    }
}