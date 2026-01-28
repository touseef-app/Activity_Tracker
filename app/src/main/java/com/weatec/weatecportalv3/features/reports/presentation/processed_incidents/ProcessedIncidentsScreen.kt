package com.weatec.weatecportalv3.features.reports.presentation.processed_incidents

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
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.checkAndRequestStoragePermission
import com.weatec.weatecportalv3.core.utils.toSnakeCase
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedIncidentReport
import com.weatec.weatecportalv3.features.reports.data.api.ProcessedLocalIncidentItem
import com.weatec.weatecportalv3.features.reports.presentation.components.rememberExportLaunchers
import com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog.SendEmailDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProcessedIncidentsScreen(
    viewModel: ProcessedIncidentsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.processedIncidentsState.collectAsState()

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

                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }

                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.processedLocalIncidentsState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DataState.Success -> {
                        viewModel.showLoader.value = false
                    }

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
                    id =
                        when (viewModel.getReportRequest.code) {
                            "incidentsProcessedByWmrc" -> R.string.processed_by_wmrc_report
                            "incidentsProcessedByInitialReview" -> R.string.processed_by_initial_review_report
                            "localIncidentsProcessedByWmrc" -> R.string.local_processed_by_wmrc_report
                            else -> R.string.reports
                        }

                ), onLeftClick = {
                    onBackClick()
                })
        },
        content = { paddingValues ->

            Column(
                Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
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
                            "Date: " +
                                    viewModel.getReportRequest.startDate + " to " + viewModel.getReportRequest.endDate,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (viewModel.getReportRequest.code == "localIncidentsProcessedByWmrc") {

                        items(viewState.processedLocalIncidentsData?.items ?: emptyList()) { item ->
                            ProcessedLocalIncidentCard(item)
                        }

                        if (viewState.totalProcessedLocalIncident != null) {
                            item {
                                Row(
                                    Modifier.padding(10.dp)
                                ) {
                                    HeadingWithText(
                                        Modifier.weight(1f),
                                        "Total Incidents",
                                        "${viewState.totalProcessedLocalIncident?.newIncidents}"
                                    )
                                    HeadingWithText(
                                        Modifier.weight(1f),
                                        "Incident Closed",
                                        "${viewState.totalProcessedLocalIncident?.incidentClosed}"
                                    )
                                    HeadingWithText(
                                        Modifier.weight(1f),
                                        "Open Incident",
                                        "${viewState.totalProcessedLocalIncident?.remainingIncidents}"
                                    )
                                }
                            }
//                            item {
//                                HeadingWithText(
//                                    Modifier.fillMaxWidth(),
//                                    "Open Incident",
//                                    "${viewState.totalProcessedLocalIncident?.newIncidents}"
//                                )
//                            }
                        }

                        item {
                            AnimatedVisibility(
                                visible = (!viewModel.showLoader.value && viewState.processedLocalIncidentsData?.items.isNullOrEmpty()),
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                NoContentView(
                                    "There are no records to display",
                                    icon = painterResource(R.drawable.tab_incident),
                                )
                            }
                        }

                    } else {
                        items(viewState.processedIncidentsData) { item ->
                            WmrcResponseTimeCard(item)
                        }

                        if (viewState.processedIncidentsData.isNotEmpty()) {
                            item {
                                Row {
                                    HeadingWithText(
                                        Modifier.weight(1f),
                                        "Sent to Local",
                                        "${viewState.total?.sendToLocal}"
                                    )
                                    HeadingWithText(
                                        Modifier.weight(1f),
                                        "Adjusted Score",
                                        "${viewState.total?.scoreAdjusted}"
                                    )
                                }
                            }
                            item {
                                HeadingWithText(
                                    Modifier.fillMaxWidth(),
                                    "Total",
                                    "${viewState.total?.total}"
                                )
                            }
                        }
                        item {
                            AnimatedVisibility(
                                visible = (!viewModel.showLoader.value && viewState.processedIncidentsData.isEmpty()),
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                NoContentView(
                                    "There are no records to display",
                                    icon = painterResource(R.drawable.tab_incident),
                                )
                            }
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

                FlowRow(
                    maxItemsInEachRow = 3,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TonalButton(
                        modifier = Modifier
                            .weight(1f)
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
                                if (viewState.processedIncidentsData.isNotEmpty() || viewState.processedLocalIncidentsData?.items?.isNotEmpty() == true) {
                                    exportLaunchers.pdfLauncher(
                                        (viewModel.getReportRequest.code?.toSnakeCase()
                                            ?: "report") + ".pdf"
                                    )
                                } else {
                                    AppToast.makeText(context, "No data to export", Toast.LENGTH_LONG)
                                        .show()
                                }
                            }
                        }
                    }

                    TonalButton(
                        modifier = Modifier
                            .weight(1f)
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
                                if (viewState.processedIncidentsData.isNotEmpty() || viewState.processedLocalIncidentsData?.items?.isNotEmpty() == true) {
                                    exportLaunchers.excelLauncher(
                                        (viewModel.getReportRequest.code?.toSnakeCase()
                                            ?: "report") + ".xls"
                                    )
                                } else {
                                    AppToast.makeText(context, "No data to export", Toast.LENGTH_LONG)
                                        .show()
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
                        if (viewState.processedIncidentsData.isNotEmpty() || viewState.processedLocalIncidentsData?.items?.isNotEmpty() == true){
                            viewModel.generatePdf(context)
                        }
                    }
                }
            }

            SendEmailDialog(
                viewModel = viewModel.sendEmailDialogViewModel,
                showDialog = viewModel.showEmailDialog.value,
                file = viewModel.cachedPdf,
                reportTitle = "Processed Incident Report",
                onDismiss = {
                    viewModel.showEmailDialog.value = false
                },
            )

        }
    )
    if (viewModel.showEmailLoader.value) {
        ProgressDialog()
    }

}

@Composable
private fun ProcessedLocalIncidentCard(data: ProcessedLocalIncidentItem) {

    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = { },
    ) {
        Column(
            Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(data.name ?: "", style = MaterialTheme.typography.bodyMedium)

            Row(
                Modifier
//                    .drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider)
//                    .padding(bottom = 10.dp)
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Total Incidents",
                    text = "${data.newIncidents ?: 0}",
                )

                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Incident Closed",
                    text = "${data.incidentClosed ?: 0}",
                )

                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Open Incident",
                    text = "${data.remainingIncidents ?: 0}",
                )
            }
        }

    }

}

@Composable
fun WmrcResponseTimeCard(data: ProcessedIncidentReport) {

    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = { },
    ) {
        Column(
            Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(data.name ?: "", style = MaterialTheme.typography.bodyMedium)

            Row(
                Modifier
//                    .drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider)
//                    .padding(bottom = 10.dp)
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Send To local",
                    text = data.sendToLocal.toString(),
                )

                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Adjust Score",
                    text = data.scoreAdjusted.toString(),
                )

                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Total",
                    text = data.total.toString(),
                )
            }
        }

    }

}
