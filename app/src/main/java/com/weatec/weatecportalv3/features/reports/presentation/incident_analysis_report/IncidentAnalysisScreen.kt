package com.weatec.weatecportalv3.features.reports.presentation.incident_analysis_report

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.presentation.TonalButton
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.checkAndRequestStoragePermission
import com.weatec.weatecportalv3.features.reports.data.IncidentCountReportItem
import com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog.SendEmailDialog
import com.weatec.weatecportalv3.features.reports.presentation.components.rememberExportLaunchers
import kotlin.math.atan2

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IncidentAnalysisScreen(
    viewModel: IncidentAnalysisViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.incidentAnalysisState.collectAsState()

    val exportLaunchers = rememberExportLaunchers(
        exportPdf = { ctx, uri -> viewModel.exportPdf(ctx, uri) },
        exportExcel = { ctx, uri -> viewModel.exportExcel(ctx, uri) }
    )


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
                    Text(viewModel.getReportRequest.startDate + " to " + viewModel.getReportRequest.endDate, style = MaterialTheme.typography.bodyMedium)
                }
                items(viewState.incidentAnalysisData) { item ->
                    ReportCard(item)
                }
                item {
                    AnimatedVisibility(
                        visible = (!viewModel.showLoader.value && viewState.incidentAnalysisData.isEmpty()),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        NoContentView(
                            "There are no records to display",
                            icon = painterResource(R.drawable.tab_incident),
                        )
                    }
                }

                item {
                    StatsPieChartScreen(viewState.incidentAnalysisData, onToggleItem = viewModel::toggleItem)
                }

                item{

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
                                    if (viewState.incidentAnalysisData.isNotEmpty()){
                                        exportLaunchers.pdfLauncher("incident_analysis_report.pdf")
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
                                    if (viewState.incidentAnalysisData.isNotEmpty()){
                                        exportLaunchers.excelLauncher("incident_analysis_report.xls")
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
                            if (viewState.incidentAnalysisData.isNotEmpty()){
                                viewModel.generatePdf(context)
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

            SendEmailDialog(
                viewModel = viewModel.sendEmailDialogViewModel,
                showDialog = viewModel.showEmailDialog.value,
                file = viewModel.cachedPdf,
                reportTitle = "Incident Analysis Report",
                onDismiss = {
                    viewModel.showEmailDialog.value = false
                },
            )
        }
    )

}

@Composable
fun ReportCard(data: IncidentCountReportItem){

    CustomElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = { },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        )
        {
            Text(data.name ?: "", style = MaterialTheme.typography.bodyMedium)
            Text("${data.count}", style = MaterialTheme.typography.bodyMedium)
        }
    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsPieChartScreen(statsList: List<IncidentCountReportItem>, onToggleItem: (String) -> Unit) {

    var selectedSlice by remember { mutableStateOf<IncidentCountReportItem?>(null) }

    LaunchedEffect(statsList.map { it.code to it.enabled to it.count }) {
        if (selectedSlice != null && statsList.none { it.code == selectedSlice?.code && it.enabled }) {
            selectedSlice = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            contentAlignment = Alignment.Center
        ) {

            PieChart(
                items = statsList.filter { it.enabled },
                onSliceLongPress = { selectedSlice = it },
                onSliceRelease = { selectedSlice = null },
                modifier = Modifier.size(250.dp)
            )

            // TOOLTIP
            selectedSlice?.let { slice ->
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${slice.shortName}: ${slice.count}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }
            }
        }
        // Toggle list (select/deselect)
        FlowRow(
            maxItemsInEachRow = 2,
            modifier = Modifier.fillMaxWidth(),
//            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            statsList.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .clickable { onToggleItem(item.code ?: "") }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.enabled,
                        colors = CheckboxDefaults.colors().copy(
                            checkedBoxColor = item.color,
                            checkedBorderColor = item.color,
                            uncheckedBorderColor = item.color
                        ),
                        onCheckedChange = { onToggleItem(item.code ?: "") }
                    )


                    Text(item.shortName ?: "", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

    }
}

@Composable
fun PieChart(
    items: List<IncidentCountReportItem>,
    onSliceLongPress: (IncidentCountReportItem) -> Unit,
    onSliceRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Detect changes in items (count / enabled / code)
    val itemsKey = remember(items) { items.map { it.code to it.enabled to it.count } }

    // Only visible slices should matter
    val visibleItems = items.filter { it.enabled }
    val total = remember(visibleItems) { visibleItems.sumOf { it.count }.toFloat() }

    Canvas(
        modifier = modifier
            .pointerInput(itemsKey) {
                detectTapGestures(
                    onPress = { offset ->

                        // Compute slice angles here (fresh each time)
                        var startAngle = 0f
                        val sliceAngles = visibleItems.map { item ->
                            val sweep = if (total == 0f) 0f else (item.count / total) * 360f
                            val result = Triple(item, startAngle, sweep)
                            startAngle += sweep
                            result
                        }

                        if (sliceAngles.isEmpty()) {
                            tryAwaitRelease()
                            onSliceRelease()
                            return@detectTapGestures
                        }

                        // Convert press position to angle
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f

                        val dx = offset.x - centerX
                        val dy = offset.y - centerY

                        val rawAngle = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
                        val fixedAngle = if (rawAngle < 0f) rawAngle + 360f else rawAngle

                        // Match which slice was pressed
                        val matched = sliceAngles.firstOrNull { (_, start, sweep) ->
                            sweep > 0f && fixedAngle >= start && fixedAngle <= start + sweep
                        }

                        matched?.let { (item, _, _) ->
                            onSliceLongPress(item)
                        }

                        tryAwaitRelease()
                        onSliceRelease()
                    }
                )
            }
    ) {

        // Draw pie
        var startAngle = 0f
        visibleItems.forEach { item ->
            val sweep = if (total == 0f) 0f else (item.count / total) * 360f

            if (sweep > 0) {
                drawArc(
                    color = item.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true
                )
            }

            startAngle += sweep
        }
    }
}



