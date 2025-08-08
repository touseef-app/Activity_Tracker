package com.example.weatec.features.reports.presentation.incident_analysis_report

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.features.reports.data.ReportData

@Composable
fun IncidentAnalysisScreen(
    viewModel: IncidentAnalysisViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.incidentAnalysisState.collectAsState()


    LaunchedEffect(Unit) {

        snapshotFlow { viewState.incidentAnalysisState }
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
            NavBar(stringResource(id = R.string.incident_analysis), onLeftClick = {
                onBackClick()
            })
        },
        content = { paddingValues ->

            LazyColumn(
//                state = listState,
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                item{}

                item {
                    Text(viewModel.getReportRequest.startDate + " and " + viewModel.getReportRequest.endDate, style = MaterialTheme.typography.bodyMedium)
                }
                items(viewState.incidentAnalysisData) { item ->
                    ReportCard(item)
                }

                item{

                    TonalButton(
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(id = R.dimen.button_large_height)),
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
                                    viewState.incidentAnalysisData,
                                    fileName = "incident_analysis_report",
                                    title = "Incident Analysis Report",
                                    dateRange = "Report Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
                                    headers = listOf("Types", "Count"),
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Types" to item.name,
                                        "Count" to item.count
                                    )
                                }
                            }
                        }
                    }

                    /*AppOutlinedFilledButton(
                        text = "Pdf",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {

                                exportPdfFile(
                                    context,
                                    viewState.incidentAnalysisData,
                                    fileName = "incident_analysis_report",
                                    title = "Incident Analysis Report",
                                    dateRange = "Report Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
                                    headers = listOf("Types", "Count"),
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Types" to item.name,
                                        "Count" to item.count
                                    )
                                }
                            }
                        }
                    }*/
                }

                item{
                    AppOutlinedFilledButton(
                        text = "Excel",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                exportExcelFile(
                                    context = context,
                                    data = viewState.incidentAnalysisData,
                                    headers = null,
                                    fileName = "incident_analysis_report",
                                    sheetName = "Incident Analysis",
                                    includeHeaders = false
                                ){ item ->
                                    mapOf(
                                        "name" to item.name,
                                        "count" to item.count
                                    )
                                }
                            }
                        }
                    }
                }

            }
            if (viewModel.showLoader.value) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {}
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
        }
    )

}

@Composable
fun ReportCard(data: ReportData){

    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = {  },
    ) {
        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween)
        {
            Text(data.name ?: "", style = MaterialTheme.typography.bodyMedium)
            Text("${ data.count }", style = MaterialTheme.typography.bodyMedium)
        }
    }

}
