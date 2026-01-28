package com.weatec.weatecportalv3.features.reports.presentation.current_user_report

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.weatec.weatecportalv3.core.presentation.IconAndTextRow
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.checkAndRequestStoragePermission
import com.weatec.weatecportalv3.features.reports.data.CurrentUserReportData
import com.weatec.weatecportalv3.features.reports.presentation.components.rememberExportLaunchers
import com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog.SendEmailDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurrentOrNewUserReportScreen(
    viewModel: CurrentOrNewUserReportViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.currentUserReportState.collectAsState()
    val listState = rememberLazyListState()

    val exportLaunchers = rememberExportLaunchers(
        exportPdf = { ctx, uri ->
            viewModel.saveExportedCsvAsPdf(ctx, uri)
        },
        exportExcel = { ctx, uri -> { } },
        exportCsv = { ctx, uri ->
            viewModel.saveExportedCsv(ctx, uri)
        }
    )
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            index?.let {
                if (index == viewState.currentOrNewUserReportData.lastIndex) {
                    viewModel.loadNextPage()
                }
            }
        }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.exportState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> { }
                    is DataState.Success -> { }
                    is DataState.Error -> {
                        AppToast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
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
        content = { paddingValues ->

            Column(
                Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ){
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {
                        AnimatedVisibility(
                            visible = (!viewModel.showLoader.value && viewState.currentOrNewUserReportData.isEmpty()),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "No data found",
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                    items(viewState.currentOrNewUserReportData) { item ->
                        UserReportCard(viewModel.isNewUserReport.value, item, {})
                    }

                    if (viewModel.showLoader.value && viewState.currentOrNewUserReportData.isNotEmpty()) {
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
                    } else {
                        item {}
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
                        isEnabled = !viewModel.showPdfLoader.value,
                        text = "Pdf", icon = {
                            if (viewModel.showPdfLoader.value) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                if (viewState.currentOrNewUserReportData.isNotEmpty()){
                                    exportLaunchers.pdfLauncher(if (viewModel.isNewUserReport.value) "new_user_report" else "current_user_report"+".pdf")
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
                                if (viewState.currentOrNewUserReportData.isNotEmpty()){
                                    exportLaunchers.csvLauncher(if (viewModel.isNewUserReport.value) "new_user_report" else "current_user_report"+".csv")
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
                        if (viewState.currentOrNewUserReportData.isNotEmpty()){
                            viewModel.generatePdf(context)
                        }
                    }
                }
            }
        },
        topBar = {
            NavBar(
                stringResource(
                    id =
                        if (viewModel.isNewUserReport.value) R.string.new_user_report
                        else R.string.current_user_report
                ), onLeftClick = {
                    onBackClick()
                })
        }
    )


    if (viewModel.showLoader.value && viewState.currentOrNewUserReportData.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    if (viewModel.showPdfLoader.value || viewModel.showExcelLoader.value || viewModel.showEmailLoader.value) {
        ProgressDialog()
    }

    SendEmailDialog(
        viewModel = viewModel.sendEmailDialogViewModel,
        showDialog = viewModel.showEmailDialog.value,
        file = viewModel.cachedPdf,
        reportTitle = if (viewModel.getReportRequest.code == "districtGroupUserReport") "Current User Report" else "New User Report",
        onDismiss = {
            viewModel.showEmailDialog.value = false
        },
    )

}

@Composable
fun UserReportCard(isNewUserReport: Boolean, userReport: CurrentUserReportData, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp,
                    horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = userReport.name ?: "",
                icon = painterResource(R.drawable.ic_name),
                border = SideBorder.BOTTOM
            )

            IconAndTextRow(
                text = userReport.companyName ?: "",
                icon = painterResource(R.drawable.ic_company),
            )

            if (!isNewUserReport) {
                IconAndTextRow(
                    text = userReport.email ?: "",
                    icon = painterResource(R.drawable.ic_email),
                )

                IconAndTextRow(
                    modifier = Modifier.fillMaxWidth(),
                    text = userReport.phone ?: "",
                    icon = painterResource(R.drawable.ic_call),
                    border = SideBorder.BOTTOM
                )
            } else {
                IconAndTextRow(
                    modifier = Modifier,
                    text = userReport.address ?: "",
                    icon = painterResource(R.drawable.ic_location),
                    border = SideBorder.BOTTOM
                )
            }

            Row(Modifier.padding(top = 10.dp)) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Congregation",
                    text = userReport.userCongregation ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Device Count",
                    text = userReport.deviceCount.toString(),
                )
            }

        }
    }
}

