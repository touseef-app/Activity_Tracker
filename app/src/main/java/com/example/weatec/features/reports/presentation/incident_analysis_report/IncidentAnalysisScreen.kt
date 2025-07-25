package com.example.weatec.features.reports.presentation.incident_analysis_report

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.generatePdfFromHtml
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.api.ReportType
import com.example.weatec.ui.theme.primaryFontFamily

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
                    AppOutlinedFilledButton(
                        text = "Pdf",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {

                                val htmlContent = """
                                        <html>
                                        <head>
                                        <style>
                                            table { width: 100%; border-collapse: collapse; }
                                            th, td { border: 1px solid #333; padding: 8px; text-align: left; }
                                            th { background-color: #f2f2f2; }
                                        </style>
                                        </head>
                                        <body>
                                        <h2>Report</h2>
                                        <br/>
                                        <p>Incident Analysis Report</p>
                                        <br/>
                                        <table>
                                            <tr><th>Name</th><th>Count</th></tr>
                                            ${viewState.incidentAnalysisData.joinToString("") {
                                                                    "<tr><td>${it.name}</td><td>${it.count}</td></tr>"
                                                                }}
                                        </table>
                                        </body>
                                        </html>
                                                """.trimIndent()

                                generatePdfFromHtml(
                                    context,
                                    htmlContent,
                                    "incident_analysis_report",
//                                    "Incident Analysis Report",
//                                    "Report Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
//                                    tableData = viewState.incidentAnalysisData
                                )

//                                generatePdfFromHtmlToFile(
//                                    context,
//                                    "incident_analysis_report",
//                                    htmlContent = generateHtmlContent(
//                                        "Incident Analysis Report",
//                                        "Report Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
//                                        viewState.incidentAnalysisData
//                                        )
//                                )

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
