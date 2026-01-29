package com.weatec.weatecportalv3.features.device_high_scoring.presentation

import android.content.Context
import android.icu.util.TimeZone
import android.net.Uri
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.device_high_scoring.data.DeviceHighScoring
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.usage_record.data.UsageRecordListFilters
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DeviceHighScoringListScreen(
    viewModel: DeviceHighScoringListViewModel = hiltViewModel(),
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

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
            if (index == viewModel.devicesHighScoringList.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    // CSV save launcher
    val createFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            saveCsvToUri(context, it, generateCsv(viewModel.devicesHighScoringList.value))
            AppToast.makeText(context, "File Saved to: $it", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.devices_high_scoring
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
                    if (PermissionsManager.canViewModule(Module.DevicesHighScoring.Export)) {
                        Image(
                            painterResource(R.drawable.ic_export),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .size(30.dp)
                                .clickable(onClick = {
                                    if (viewModel.devicesHighScoringList.value.isNotEmpty()) {
                                        createFileLauncher.launch("devices.csv")
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "No Data to export",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }),
                        )
                    }
                }
            })

        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
//            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
//            DatePickerTextField(
//                value = viewModel.selectedDate.value,
//                onValueChange = {
//                    if (PermissionsManager.canViewModule(Module.DevicesHighScoring.View)) {
//                        viewModel.selectedDate.value = it
//                        viewModel.resetList()
//                    } else {
//                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
//                            .show()
//                    }
//                },
//                label = stringResource(R.string.select_month),
//                placeholder = "dd/mm/yyyy",
//                inputFormat = UsageRecordListFilters.Companion.DATE_FORMAT,
//                displayFormat = "dd/MM/yyyy",
//                timeZone = TimeZone.getTimeZone("UTC")
//            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {
                    Spacer(modifier = Modifier.padding(0.dp))
                }
                val devicesHighScoringList = viewModel.devicesHighScoringList.value
                items(devicesHighScoringList) { item ->
                    DeviceHighScoringCard(item)
                }

                item {
                    Spacer(modifier = Modifier.padding(5.dp))
                }
                if (viewModel.showLoader.value && viewModel.devicesHighScoringList.value.isNotEmpty()) {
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

    if (viewModel.showLoader.value  && viewModel.devicesHighScoringList.value.isEmpty()) {
        ProgressDialog()
    }

}

@Composable
private fun DeviceHighScoringCard(
    data: DeviceHighScoring,
) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.device_name),
                    text = data.nameTx ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.user_name),
                    text = data.userName ?: "N/A",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.congregation),
                    text = data.groupName ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.one_month_back_data),
                    text = "${data.oneMonthBackData}",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.two_months_back_data),
                    text = "${data.twoMonthBackData}",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.three_months_back_data),
                    text = "${data.threeMonthBackData}",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.total_records),
                text = "${data.total}",
            )
        }
    }
}


private fun saveCsvToUri(context: Context, uri: Uri, csvData: String) {
    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
        outputStream.write(csvData.toByteArray())
    }
}

private fun generateCsv(devices: List<DeviceHighScoring>): String {
    val header = "devices_high_scoring_id,name_tx,device_tx,user_name,group_name,creat_dt,one_month_back_data,two_month_back_data,three_month_back_data,total"

    val rows = devices.joinToString("\n") { device ->
        "${device.devicesHighScoringId}," +
                "\"${device.nameTx}\"," +
                "\"${device.deviceTx}\"," +
                "\"${device.userName}\"," +
                "\"${device.groupName}\"," +
                "\"${device.creatDt}\"," +
                "${device.oneMonthBackData}," +
                "${device.twoMonthBackData}," +
                "${device.threeMonthBackData}," +
                "${device.total}"
    }

    return "$header\n$rows"
}
