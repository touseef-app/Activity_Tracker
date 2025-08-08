package com.example.weatec.features.reports.presentation.processed_incidents

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.core.utils.toSnakeCase
import com.example.weatec.features.reports.data.api.ProcessedIncidentReport

@Composable
fun ProcessedIncidentsScreen(
    viewModel: ProcessedIncidentsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.processedIncidentsState.collectAsState()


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
            NavBar(stringResource(id =
                when(viewModel.getReportRequest.code){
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
                Modifier.padding(paddingValues).fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.padding_screens))
            ){
                LazyColumn(
//                state = listState,
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {}

                    item {
                        Text(
                            "Date :" +
                                    viewModel.getReportRequest.startDate + " to " + viewModel.getReportRequest.endDate,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    items(viewState.processedIncidentsStateData) { item ->
                        WmrcResponseTimeCard(item)
                    }

                    if (viewState.processedIncidentsStateData.isNotEmpty()) {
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
                                    viewState.processedIncidentsStateData,
                                    fileName = (viewModel.getReportRequest.code?.toSnakeCase() ?: "report"),
                                    title = "Processed Incident Report",
                                    dateRange = "Report Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
                                    headers = listOf(
                                        "Full Name",
                                        "Sent To Local",
                                        "Adjusted Score",
                                        "Total",
                                    ),
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Full Name" to item.name,
                                        "Sent To Local" to item.sendToLocal,
                                        "Adjusted Score" to item.scoreAdjusted,
                                        "Total" to item.total,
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
                            viewState.processedIncidentsStateData,
                            fileName = (viewModel.getReportRequest.code?.toSnakeCase() ?: "report"),
                            title = "Processed Incident Report",
                            dateRange = "Report Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
                            headers = listOf(
                                "Full Name",
                                "Sent To Local",
                                "Adjusted Score",
                                "Total",
                            ),
                            includeHeaders = true
                        ){ item ->
                            mapOf(
                                "Full Name" to item.name,
                                "Sent To Local" to item.sendToLocal,
                                "Adjusted Score" to item.scoreAdjusted,
                                "Total" to item.total,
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
                                    data = viewState.processedIncidentsStateData,
                                    headers = listOf(
                                        "Full Name",
                                        "Sent To Local",
                                        "Adjusted Score",
                                        "Total",
                                    ),
                                    fileName = (viewModel.getReportRequest.code?.toSnakeCase() ?: "report"),
                                    sheetName = "Processed Incident Report",
                                    includeHeaders = true
                                ) { item ->
                                    mapOf(
                                        "Full Name" to item.name,
                                        "Sent To Local" to item.sendToLocal,
                                        "Adjusted Score" to item.scoreAdjusted,
                                        "Total" to item.total,
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }
    )

}

@Composable
fun WmrcResponseTimeCard(data: ProcessedIncidentReport){

    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = {  },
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
            ){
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
