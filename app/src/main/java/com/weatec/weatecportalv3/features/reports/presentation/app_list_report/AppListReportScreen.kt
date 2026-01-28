package com.weatec.weatecportalv3.features.reports.presentation.app_list_report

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
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.checkAndRequestStoragePermission
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.presentation.components.AppInfoCard
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.CommonDataViewModel
import com.weatec.weatecportalv3.features.reports.presentation.components.rememberExportLaunchers
import com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog.SendEmailDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppListReportScreen(
    viewModel: AppListReportViewModel = hiltViewModel(),
    commonDataViewModel: CommonDataViewModel,
    onBackClick: () -> Unit = {},
    onAppClick: (App) -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.appListReportState.collectAsState()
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
                if (index == viewState.apps.lastIndex) {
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
        topBar = {
            NavBar(stringResource(id = R.string.app_list_report), onLeftClick = {
                onBackClick()
            })
        },
        content = { paddingValues ->

            Column(Modifier
                .padding(paddingValues)
                .padding(dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {
                        Text("The grid below shows score change data for incidents created between "+
                                viewModel.getReportRequest.startDate + " and " + viewModel.getReportRequest.endDate, style = MaterialTheme.typography.bodyMedium)
                    }

                    item {
                        AnimatedVisibility(
                            visible = (!viewModel.showLoader.value && viewState.apps.isEmpty()),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "No Incidents found",
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                    items(viewState.apps) { item ->
                        AppInfoCard(item, true, commonDataViewModel) {
                            onAppClick(item)
                        }
                    }

                    if (viewModel.showLoader.value && viewState.apps.isNotEmpty()) {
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
                                if (viewState.apps.isNotEmpty()){
                                    exportLaunchers.pdfLauncher("app_list_report.pdf")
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
                                if (viewState.apps.isNotEmpty()){
                                    exportLaunchers.csvLauncher("app_list_report.csv")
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
                        if (viewState.apps.isNotEmpty()){
                            viewModel.generatePdf(context)
                        }
                    }
                }

            }
        }
    )


    if (viewModel.showLoader.value && viewState.apps.isEmpty()) {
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
        reportTitle = "App List Report",
        onDismiss = {
            viewModel.showEmailDialog.value = false
        },
    )

}

