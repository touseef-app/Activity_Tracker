package com.example.weatec.features.reports.presentation.score_adjustment_analysis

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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.features.reports.presentation.components.IncidentCard

@Composable
fun ScoreAdjAnalysisScreen(
    viewModel: ScoreAdjAnalysisViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.scoreAjdReportState.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            index?.let {
                if ((index - 3) == viewState.scoreAdjReportData.lastIndex) {
                    viewModel.loadNextPage()
                }
            }
        }
    }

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
            NavBar(stringResource(id = R.string.score_adjustment_analysis), onLeftClick = {
                onBackClick()
            })
        },
        content = { paddingValues ->

            Column(Modifier
                .padding(paddingValues)
                .padding(horizontal = dimensionResource(R.dimen.padding_screens))) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {}

                    item {
                        Text("The grid below shows score change data for incidents created between "+
                                viewModel.getReportRequest.startDate + " and " + viewModel.getReportRequest.endDate, style = MaterialTheme.typography.bodyMedium)
                    }

                    item {
                        AnimatedVisibility(
                            visible = (!viewModel.showLoader.value && viewState.scoreAdjReportData.isEmpty()),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "No Incidents found",
                                icon = painterResource(R.drawable.tab_incident),)
                        }
                    }

                    items(viewState.scoreAdjReportData) { item ->
                        IncidentCard(item, {})
                    }

                    if (viewModel.showLoader.value && viewState.scoreAdjReportData.isNotEmpty()) {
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
                                    viewState.scoreAdjReportData,
                                    fileName = "score_adjustment_analysis",
                                    title = "Score Adjustment Analysis Report",
                                    dateRange = "Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
                                    headers = listOf(
                                        "Date",
                                        "User Name",
                                        "Incident Name",
                                        "Description",
                                        "Score Change",
                                        "Current Score",
                                        "Current Status"),
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Date" to item.createdAt,
                                        "User Name" to item.userName,
                                        "Incident Name" to item.name,
                                        "Description" to item.description,
                                        "Score Change" to item.scoreChangeTotal,
                                        "Current Score" to item.score,
                                        "Current Status" to item.status,
                                    )
                                }
                            }
                        }
                    }

                    /*AppOutlinedFilledButton(
                        text = "Pdf",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)){
                                exportPdfFile(
                                    context,
                                    viewState.scoreAdjReportData,
                                    fileName = "score_adjustment_analysis",
                                    title = "Score Adjustment Analysis Report",
                                    dateRange = "Date Range: ${viewModel.getReportRequest.startDate} - ${viewModel.getReportRequest.startDate}",
                                    headers = listOf(
                                        "Date",
                                        "User Name",
                                        "Incident Name",
                                        "Description",
                                        "Score Change",
                                        "Current Score",
                                        "Current Status"),
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Date" to item.createdAt,
                                        "User Name" to item.userName,
                                        "Incident Name" to item.name,
                                        "Description" to item.description,
                                        "Score Change" to item.scoreChangeTotal,
                                        "Current Score" to item.score,
                                        "Current Status" to item.status,
                                    )
                                }
                            }
                        }
                    }*/

                    AppOutlinedFilledButton(
                        text = "Excel",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                exportExcelFile(
                                    context = context,
                                    data = viewState.scoreAdjReportData,
                                    headers = listOf(
                                        "Date",
                                        "User Name",
                                        "Incident Name",
                                        "Description",
                                        "Score Change",
                                        "Current Score",
                                        "Current Status"),
                                    fileName = "score_adjustment_report",
                                    sheetName = "Score Adjustment",
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Date" to item.createdAt,
                                        "User Name" to item.userName,
                                        "Incident Name" to item.name,
                                        "Description" to item.description,
                                        "Score Change" to item.scoreChangeTotal,
                                        "Current Score" to item.score,
                                        "Current Status" to item.status,
                                    )
                                }
                            }
                        }
                    }
                }

            }
        }
    )


    if (viewModel.showLoader.value && viewState.scoreAdjReportData.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

}

