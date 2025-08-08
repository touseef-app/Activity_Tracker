package com.example.weatec.features.reports.presentation.users_list

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.exportUsersWithDevicesExcel
import com.example.weatec.core.utils.exportUsersWithDevicesPdf
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.reports.data.api.UserWithDevices

@Composable
fun UsersListScreen(
    viewModel: UsersListViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.usersState.collectAsState()
    val expandedUserIds = remember { mutableStateMapOf<Int, Boolean>() }


    LaunchedEffect(Unit) {

        snapshotFlow { viewState.dataState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> { viewModel.showLoader.value = false }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        Toast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(stringResource(id = R.string.user_list), onLeftClick = {
                onBackClick()
            })
        },
        content = { paddingValues ->

            Column(modifier = Modifier
                .padding(paddingValues)
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens))){
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {}

                    items(viewState.usersData) { item ->
                        val isExpanded = expandedUserIds[item.userId ?: -1] == true
                        UserWithDevicesCard(
                            item,
                            isExpanded = isExpanded,
                            onToggleExpand = {
                                val userId = item.userId ?: return@UserWithDevicesCard
                                expandedUserIds[userId] = !(expandedUserIds[userId] ?: false)
                            })
                    }

                    if (viewState.usersData.isNotEmpty()) {
                        item {
                            Row {
                                HeadingWithText(
                                    Modifier.weight(1f),
                                    "Total Users",
                                    "${viewState.usersData.size}"
                                )
                                HeadingWithText(
                                    Modifier.weight(1f),
                                    "Total Devices",
                                    "${viewState.totalDevicesCount}"
                                )
                            }
                        }
                        item {
                            HeadingWithText(
                                Modifier.fillMaxWidth(),
                                "Average Devices Per User",
                                "${viewState.averageDevicesPerUser}"
                            )
                        }
                    }
                    item {}

                    if (viewModel.showLoader.value) {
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
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AppOutlinedFilledButton(
                        text = "Pdf",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity))
                            {
                                exportUsersWithDevicesPdf(
                                    context = context,
                                    data = viewState.usersData,
                                    fileName = "user_list_report",
                                    dateRange = "Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.endDate}",
                                    deviceHeaders = listOf("Device Name", "Platform", "Type", "Notes"),
                                    deviceRowMapper = { device ->
                                        mapOf(
                                            "Device Name" to device.deviceName,
                                            "Platform" to device.platform,
                                            "Type" to device.source,
                                            "Notes" to device.notes,
                                        )
                                    },
                                )
                            }
                        }
                    }
                    AppOutlinedFilledButton(
                        text = "Excel",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                exportUsersWithDevicesExcel(
                                    context = context,
                                    data = viewState.usersData,
                                    fileName = "user_list_report",
                                )
                            }
                        }
                    }
                }
            }


        }
    )

}

@Composable
fun UserWithDevicesCard(data: UserWithDevices, isExpanded: Boolean, onToggleExpand: () -> Unit){
    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = {  },
    ) {
        Row(Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 10.dp, end = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically)
        {
            Spacer(Modifier.width(5.dp))
            IconButton(
                {
                    onToggleExpand()
                }, modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(5.dp))
            Text(data.userName ?: "", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(data.email ?: "", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
        AnimatedVisibility(
            visible = (isExpanded),
            enter = fadeIn(),
            exit = fadeOut()
        ) {

            if (data.devices.isNullOrEmpty()){
                NoContentView(
                    "No Devices found",
                    icon = painterResource(R.drawable.tab_devices),
                    )
            } else{
                Column(Modifier.padding(horizontal = dimensionResource(R.dimen.padding_cards_content), vertical = dimensionResource(R.dimen.padding_cards_content)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))) {

                    data.devices.forEach { device ->
                        DeviceReportCard(device) {}
                    }

                    Row {
                        HeadingWithText(
                            Modifier.weight(1f),
                            "Count",
                            "${data.devices.size}"
                        )
                        HeadingWithText(
                            Modifier.weight(1f),
                            "Devices of this User",
                            "${data.devices.size}"
                        )
                    }
                }
            }
        }


    }

}

@Composable
private fun DeviceReportCard(device: Device, onClick: () -> Unit) {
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
                text = device.deviceName ?: "N/A", icon = null, border = SideBorder.BOTTOM
            )

            Row {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.platform ?: "N/A",
                    icon = painterResource(R.drawable.ic_device_platform),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = device.source ?: "N/A",
                    icon = painterResource(R.drawable.ic_device_organization),
                )
            }

            IconAndTextRow(
                modifier = Modifier.fillMaxWidth(),
                text = device.createdDate ?: "NA",
                icon = painterResource(R.drawable.ic_clock),
            )
            HeadingWithText(
                Modifier.fillMaxWidth(),
                "Notes",
                device.notes ?: "NA"
            )


        }
    }
}

