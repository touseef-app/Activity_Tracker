package com.example.weatec.features.reports.presentation.processed_incidents

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.features.reports.data.ReportData
import com.example.weatec.features.reports.data.api.ProcessedIncidentReport
import com.example.weatec.features.reports.data.api.WmrcTimeData
import com.example.weatec.ui.theme.LocalColors

@Composable
fun ProcessedIncidentsScreen(
    viewModel: ProcessedIncidentsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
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
                    Text("Date :" +
                        viewModel.getReportRequest.startDate + " to " + viewModel.getReportRequest.endDate,
                        style = MaterialTheme.typography.bodyMedium)
                }

                items(viewState.processedIncidentsStateData) { item ->
                    WmrcResponseTimeCard(item)
                }

                if (viewState.processedIncidentsStateData.isNotEmpty()){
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
