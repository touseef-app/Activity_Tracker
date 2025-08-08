package com.example.weatec.features.reports.presentation.system_report

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.features.reports.data.SystemReportData

@Composable
fun SystemReportScreen(
    viewModel: SystemReportViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.systemReportState.collectAsState()
//    val listState = rememberLazyListState()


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
            NavBar(stringResource(
                id = R.string.system_report
            ), onLeftClick = {
                onBackClick()
            })
        },
        content = { paddingValues ->

            Column(
                Modifier.padding(paddingValues).fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.padding_screens))
            ) {
                LazyColumn(
//                state = listState,
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {}

                    item {
                        Text(
                            "Date Range: " +
                                    viewModel.getReportRequest.startDate + " thru " + viewModel.getReportRequest.endDate,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    item {
                        AnimatedVisibility(
                            visible = (!viewModel.showLoader.value && viewState.systemReportData.isEmpty()),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "There are no records to display",
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                    items(viewState.systemReportData) { item ->
                        SystemReportCard(item, {})
                    }

                }

                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    TonalButton(
                        modifier = Modifier.weight(1f).height(dimensionResource(id = R.dimen.button_large_height)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary,
                            containerColor = Color.Transparent,
                        ),
                        border = BorderStroke(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        ),
                        text = "Pdf", icon = {
                            if (viewModel.showPdfLoader.value) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp), color = Color.White
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd,
                        isEnabled = !viewModel.showPdfLoader.value
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                viewModel.exportPdf(
                                    context,
                                    viewState.systemReportData,
                                    fileName = "system_report",
                                    title = "System Report",
                                    dateRange = "",
                                    headers = listOf(
                                        "Month",
                                        "Users",
                                        "Devices",
                                        "URL/Month",
                                        "URL/Day",
                                        "Incdt/Month",
                                        "Percent",
                                        "Sent To Local",
                                    ),
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Month" to item.month,
                                        "Users" to item.users,
                                        "Devices" to item.devices,
                                        "URL/Month" to item.urls,
                                        "URL/Day" to item.urlsDay,
                                        "Incdt/Month" to item.incidents,
                                        "Percent" to item.percent,
                                        "Sent To Local" to item.sentToLocal,
                                    )
                                }
                            }
                        }
                    }

                    /*AppOutlinedFilledButton(
                        text = "Pdf",
                    ) {
                        exportPdfFile(
                            context,
                            viewState.systemReportData,
                            fileName = "system_report",
                            title = "System Report",
                            dateRange = "",
                            headers = listOf(
                                "Month",
                                "Users",
                                "Devices",
                                "URL/Month",
                                "URL/Day",
                                "Incdt/Month",
                                "Percent",
                                "Sent To Local",
                            ),
                            includeHeaders = true
                        ){ item ->
                            mapOf(
                                "Month" to item.month,
                                "Users" to item.users,
                                "Devices" to item.devices,
                                "URL/Month" to item.urls,
                                "URL/Day" to item.urlsDay,
                                "Incdt/Month" to item.incidents,
                                "Percent" to item.percent,
                                "Sent To Local" to item.sentToLocal,
                            )
                        }
                    }*/

                    AppOutlinedFilledButton(
                        text = "Excel",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                exportExcelFile(
                                    context = context,
                                    data = viewState.systemReportData,
                                    headers = listOf(
                                        "Month",
                                        "Users",
                                        "Devices",
                                        "URL/Month",
                                        "URL/Day",
                                        "Incdt/Month",
                                        "Percent",
                                        "Sent To Local",
                                    ),
                                    fileName = "system_report",
                                    sheetName = "System Report",
                                    includeHeaders = true
                                ) { item ->
                                    mapOf(
                                        "Month" to item.month,
                                        "Users" to item.users,
                                        "Devices" to item.devices,
                                        "URL/Month" to item.urls,
                                        "URL/Day" to item.urlsDay,
                                        "Incdt/Month" to item.incidents,
                                        "Percent" to item.percent,
                                        "Sent To Local" to item.sentToLocal,
                                    )
                                }
                            }
                        }
                    }
                }

            }
        }
    )


    if (viewModel.showLoader.value && viewState.systemReportData.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

}

@Composable
fun SystemReportCard(data: SystemReportData, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Month",
                    text = data.month ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Users",
                    text = data.users ?: "N/A",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Devices",
                    text = data.devices ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "UsageTotal",
                    text = data.usageTotal ?: "N/A",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Phone Devices",
                    text = data.phoneDevices ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Incdt/Month",
                    text = data.incidents.toString() ?: "N/A",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Percent",
                    text = String.format("%.4f", data.percent)+"%",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Send to Local",
                    text = data.sentToLocal ?: "N/A",
                )
            }


        }
    }
}


