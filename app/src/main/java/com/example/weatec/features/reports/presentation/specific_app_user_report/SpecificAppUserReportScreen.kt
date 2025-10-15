package com.example.weatec.features.reports.presentation.specific_app_user_report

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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.features.reports.data.SpecificAppUserReportData
import com.example.weatec.features.reports.data.SystemReportData
import com.example.weatec.features.reports.data.api.BasicReportRequest
import com.example.weatec.features.users.data.RuleData

@Composable
fun SpecificAppUserReportScreen(
    viewModel: SpecificAppUserReportViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.specificAppUserReportState.collectAsState()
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
                id = R.string.specific_app_user_report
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

                    item {}

                    item {
                        FilterAndReportInfoCard(
                            filterInfo = viewModel.getReportRequest,
                            totalUsers = viewState.data?.count?.users ?: 0,
                            numberOfPhones = viewState.data?.count?.phoneDevices ?: 0,
                            numberOfDevices = viewState.data?.count?.otherDevices ?: 0,
                        )
                    }

                    item {
                        AnimatedVisibility(
                            visible = (!viewModel.showLoader.value && viewState.data == null),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "There are no records to display",
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                    items(viewState.data?.users ?: emptyList()) { item ->
//                        SystemReportCard(item, {})
                    }

                }

                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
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
                                    modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd,
                        isEnabled = !viewModel.showPdfLoader.value
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
//                                viewModel.exportPdf(context)
                            }
                        }
                    }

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
                        text = "Excel", icon = {
                            if (viewModel.showExcelLoader.value) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd,
                        isEnabled = !viewModel.showExcelLoader.value
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
//                                viewModel.exportExcel(context)
                            }
                        }
                    }
                }

            }
        }
    )


    if (viewModel.showLoader.value && viewState.data == null) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

}

@Composable
private fun FilterAndReportInfoCard(
    modifier: Modifier = Modifier,
    filterInfo: BasicReportRequest,
    totalUsers: Int,
    numberOfPhones: Int,
    numberOfDevices: Int,
) {
    CustomElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding( horizontal =  dimensionResource(R.dimen.padding_cards_content))
                .padding( vertical =  dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Text(
                "Date Range: " +
                        filterInfo.startDate + " thru " + filterInfo.endDate,
                style = MaterialTheme.typography.bodyMedium
            )

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Total Users:",
                    text = "$totalUsers",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "No. of Phones:",
                    text = "$numberOfPhones",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "No. of Other Devices:",
                    text = "$numberOfDevices",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Group:",
                    text = filterInfo.appGroupName ?: "",
                )
            }

            HeadingWithText(
                modifier = Modifier.fillMaxWidth(),
                headingText = "App package:",
                text = filterInfo.appPackageName ?: "",
            )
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


