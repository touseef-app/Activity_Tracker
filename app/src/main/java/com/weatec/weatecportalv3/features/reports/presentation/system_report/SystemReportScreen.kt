package com.weatec.weatecportalv3.features.reports.presentation.system_report

import android.app.Activity
import android.widget.Toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.checkAndRequestStoragePermission
import com.weatec.weatecportalv3.features.reports.data.SystemReportData
import com.weatec.weatecportalv3.features.reports.presentation.components.rememberExportLaunchers
import com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog.SendEmailDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SystemReportScreen(
    viewModel: SystemReportViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.systemReportState.collectAsState()
//    val listState = rememberLazyListState()

    val exportLaunchers = rememberExportLaunchers(
        exportPdf = { ctx, uri -> viewModel.exportPdf(ctx, uri) },
        exportExcel = { ctx, uri -> viewModel.exportExcel(ctx, uri) }
    )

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
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.sendEmailState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showEmailLoader.value = true
                    }
                    is DataState.Success -> {
                        viewModel.showEmailLoader.value = false
                    }
                    is DataState.Error -> {
                        viewModel.showEmailLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                stringResource(
                    id = R.string.system_report
                ), onLeftClick = {
                    onBackClick()
                })
        },
        content = { paddingValues ->

            Column(
                Modifier.padding(paddingValues).fillMaxWidth().padding(dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                LazyColumn(
//                state = listState,
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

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

                FlowRow(
                    maxItemsInEachRow = 3,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TonalButton(
                        modifier = Modifier.weight(1f)
                            .height(dimensionResource(id = R.dimen.button_large_height)),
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
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd,
                        isEnabled = !viewModel.showPdfLoader.value
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                if (viewState.systemReportData.isNotEmpty()){
                                    exportLaunchers.pdfLauncher("system_report.pdf")
                                }else{
                                    AppToast.makeText(context, "No data to export", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }

                    TonalButton(
                        modifier = Modifier.weight(1f)
                            .height(dimensionResource(id = R.dimen.button_large_height)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary,
                            containerColor = Color.Transparent,
                        ),
                        border = BorderStroke(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        ),
                        text = "Excel", icon = {
                            if (viewModel.showExcelLoader.value) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd,
                        isEnabled = !viewModel.showExcelLoader.value
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                if (viewState.systemReportData.isNotEmpty()){
                                    exportLaunchers.excelLauncher("system_report.xls")
                                }else{
                                    AppToast.makeText(context, "No data to export", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }

                    TonalButton(
                        modifier = Modifier.weight(1f)
                            .height(dimensionResource(id = R.dimen.button_large_height)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary,
                            containerColor = Color.Transparent,
                        ),
                        border = BorderStroke(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        ),
                        text = "Email", icon = {
                            if (viewModel.showEmailLoader.value) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd,
                        isEnabled = !viewModel.showEmailLoader.value
                    ) {
                        if (viewState.systemReportData.isNotEmpty()){
                            viewModel.generatePdf(context)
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

    if (viewModel.showEmailLoader.value){
        ProgressDialog()
    }

    SendEmailDialog(
        viewModel = viewModel.sendEmailDialogViewModel,
        showDialog = viewModel.showEmailDialog.value,
        file = viewModel.cachedPdf,
        reportTitle = "System Report",
        onDismiss = {
            viewModel.showEmailDialog.value = false
        },
    )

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
                    text = String.format("%.4f", data.percent) + "%",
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


