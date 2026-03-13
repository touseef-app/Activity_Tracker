package com.weatec.weatecportalv3.features.scoring_dashboard.presentation.scoring_dashboard

import android.R.attr.label
import android.icu.util.TimeZone
import android.widget.Toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.toLowerCase
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.BarChartData
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.GroupedBarChart
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.PointData
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.core.utils.toSnakeCase
import com.weatec.weatecportalv3.features.apps.presentation.app_groups.add_app_group_dialog.AddAppGroupDialog
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.Stats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.TimeStats
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

@Composable
fun ScoringDashboardScreen(
    viewModel: ScoringDashboardViewModel = hiltViewModel(),
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val dataState by viewModel.dataState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.scoring_dashboard
            ), leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                drawerController.open()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            })

        LazyColumn(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            dataState.stats.behind?.let {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Scoring is $it behind", style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = primaryFontFamily,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            IconButton({
                                viewModel.loadData()
                            }, modifier = Modifier.size(20.dp)) {
                                Icon(
                                    painterResource(R.drawable.ic_reload),
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                TimeInfo(viewModel)
            }

            item {
                val events = listOf<EventInfo?>(
                    EventInfo(
                        "Received Today",
                        dataState.stats.stats?.today?.totalEventsFetched ?: 0,
                        painterResource(R.drawable.ic_stats_check)
                    ),
                    EventInfo(
                        "Received (6h)",
                        dataState.stats.stats?.last6Hours?.totalEventsFetched ?: 0,
                        painterResource(R.drawable.ic_stat_wave)
                    ),
                    EventInfo(
                        "Scored Today",
                        dataState.stats.stats?.today?.totalInsertedEvents ?: 0,
                        painterResource(R.drawable.ic_stats_check)
                    ),
                    EventInfo(
                        "Scored (6h)",
                        dataState.stats.stats?.last6Hours?.totalInsertedEvents ?: 0,
                        painterResource(R.drawable.ic_stat_wave)
                    ),
                    EventInfo(
                        "Ignored today",
                        dataState.stats.stats?.today?.ignoredEvents ?: 0,
                        painterResource(R.drawable.ic_stat_fail)
                    ),
                    EventInfo(
                        "Failed Today",
                        dataState.stats.stats?.today?.failedEvents ?: 0,
                        painterResource(R.drawable.ic_stat_fail)
                    )
                )
                Column(
                    modifier = Modifier.padding(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    events.chunked(3).forEach { it ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            it.forEach { info ->
                                Box(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (info != null) {
                                        EventsCountCard(info)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                DataTabs(viewModel)
            }

            dataState.chartData?.let {
                item {
                    DataChartView(viewModel)
                }
            }

            item {

            }

        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }

    AnimatedVisibility(
        visible = viewModel.showTimeDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        ChangeSyncTimeDialog(onBackClick = {
            viewModel.showTimeDialog.value = false
        }, onSave = {
            viewModel.updateSyncTime(it)
            viewModel.showTimeDialog.value = false
        })
    }

}

@Composable
private fun DataTabs(viewModel: ScoringDashboardViewModel) {
    val titles = listOf(
        "Event Data", "Source Data", "Lookup Data"
    )
    var tabIndex by remember { mutableIntStateOf(0) }
    val dataState by viewModel.dataState.collectAsState()

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        SecondaryTabRow(
            selectedTabIndex = tabIndex,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            titles.forEachIndexed { index, title ->
                Tab(
                    text = { Text(title) },
                    selected = tabIndex == index,
                    onClick = { tabIndex = index })
            }
        }
        when (tabIndex) {
            0 -> {
                dataState.stats.stats?.last1Hour?.let {
                    EventDataView("Last 1 Hour", it)
                }
                dataState.stats.stats?.last24Hours?.let {
                    EventDataView("Last 24 Hours", it)
                }
            }

            1 -> {
                SourceDataView("Everaccountable Data", dataState.stats)
//                SourceDataView("SA Data",
//                    ScoringDashboardStats(
//                        stats = Stats(
//                            last1Hour = TimeStats(),
//                            today = TimeStats(),
//                            yesterday = TimeStats()
//                        )
//                    )
//                )
            }

            2 -> {
                LookupDataView("SA1 Lookups")
                LookupDataView("SA2 Lookups")
                LookupDataView("ZVELO Lookups")
            }
        }
    }
}

@Composable
private fun DataChartView(viewModel: ScoringDashboardViewModel) {

    val dataState by viewModel.dataState.collectAsState()

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            DatePickerTextField(
                modifier = Modifier.fillMaxWidth(),
                value = viewModel.startDate.value,
                onValueChange = { viewModel.startDate.value = it },
                label = stringResource(R.string.start_date) + ":",
                inputFormat = IncidentListFilters.Companion.DATE_FORMAT,
                displayFormat = "yyyy-MM-dd",
                timeZone = TimeZone.getTimeZone("UTC")
            )

            DatePickerTextField(
                modifier = Modifier.fillMaxWidth(),
                value = viewModel.endDate.value,
                onValueChange = { viewModel.endDate.value = it },
                label = stringResource(R.string.end_date) + ":",
                inputFormat = IncidentListFilters.Companion.DATE_FORMAT,
                displayFormat = "yyyy-MM-dd",
                timeZone = TimeZone.getTimeZone("UTC")
            )

            FormDropdown(
                modifier = Modifier.fillMaxWidth(),
                options = dataState.sourcesList,
                selectedOption = viewModel.selectedSource.value,
                onOptionSelected = { viewModel.selectedSource.value = it },
                getLabel = { it.label },
                label = stringResource(R.string.source) + ":",
                isLoading = dataState.sourcesState == DataState.Loading,
                showClearButton = viewModel.selectedSource.value != null,
                onClearDropDown = { viewModel.selectedSource.value = null },
                placeholder = "Select...",
                validator = null,
            )

            AppFilledButton(modifier = Modifier.fillMaxWidth(), text = stringResource(R.string.search)) {
                viewModel.getDateWiseStats()
            }

            Text(
                "Events Overview", style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            dataState.chartData?.let {
                GroupedBarChart(
                    it
                )
            }
        }
    }
}


@Composable
private fun LookupDataView(title: String) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title, style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            LookupDataViewRow("Total (1h)", "0")
            LookupDataViewRow("From API (1h)", "0")
            LookupDataViewRow("From Cache (1h)", "0")
            LookupDataViewRow("Failed (1h)", "0", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun LookupDataViewRow(
    label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label, style = TextStyle(
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                color = LocalColors.current.textFieldHint
            )
        )
        Text(
            value, style = TextStyle(
                fontSize = 12.sp, fontFamily = primaryFontFamily, color = color
            )
        )
    }
}

@Composable
private fun EventDataView(title: String, stats: TimeStats) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title, style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    "Ignored: ${stats.ignoredEvents}", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row {
                    val textStyle = TextStyle(
                        fontSize = 13.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        "Event Type", style = textStyle,
                        modifier = Modifier.weight(2f),
                    )
                    Text(
                        "Inserted", style = textStyle,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Received", style = textStyle,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
                HorizontalDivider()
            }
            EventDataViewRow(
                "App Activity",
                inserted = stats.insertedAppActivity ?: 0,
                received = stats.totalAppActivity ?: 0
            )
            EventDataViewRow(
                "App Report",
                inserted = stats.insertedAppReport ?: 0,
                received = stats.totalAppReport ?: 0
            )
            EventDataViewRow(
                "Visited Url",
                inserted = stats.insertedVisitedUrl ?: 0,
                received = stats.totalVisitedUrl ?: 0
            )
            EventDataViewRow(
                "Search Results Url",
                inserted = stats.insertedSearchResultUrl ?: 0,
                received = stats.totalSearchResultUrl ?: 0
            )
            EventDataViewRow(
                "Screenshot Only",
                inserted = stats.insertedScreenshotOnly ?: 0,
                received = stats.totalScreenshotOnly ?: 0
            )
            EventDataViewRow(
                "Total",
                inserted = stats.totalInsertedEvents ?: 0,
                received = stats.totalEventsFetched ?: 0
            )
        }
    }
}

@Composable
private fun EventDataViewRow(label: String, inserted: Int, received: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val textStyle = TextStyle(
            fontSize = 14.sp,
            fontFamily = primaryFontFamily,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            label, style = textStyle,
            modifier = Modifier.weight(2f),
        )
        Text(
            "$inserted", style = textStyle,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            color = Color(0xFF22C55E)
        )
        Text(
            "$received", style = textStyle,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SourceDataView(title: String, stats: ScoringDashboardStats) {

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title, style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            stats.stats?.last1Hour?.let {
                SourceDataViewRow(
                    "Last Hour",
                    received = "${it.totalEventsFetched ?: 0}",
                    inserted = "${it.totalInsertedEvents ?: 0}",
                    ignored = "${it.ignoredEvents ?: 0}",
                    failed = "${it.failedEvents ?: 0}",
                )
                HorizontalDivider()
            }
            stats.stats?.today?.let {
                SourceDataViewRow(
                    "Today",
                    received = "${it.totalEventsFetched ?: 0}",
                    inserted = "${it.totalInsertedEvents ?: 0}",
                    ignored = "${it.ignoredEvents ?: 0}",
                    failed = "${it.failedEvents ?: 0}",
                )
                HorizontalDivider()
            }
            stats.stats?.yesterday?.let {
                SourceDataViewRow(
                    "Yesterday",
                    received = "${it.totalEventsFetched ?: 0}",
                    inserted = "${it.totalInsertedEvents ?: 0}",
                    ignored = "${it.ignoredEvents ?: 0}",
                    failed = "${it.failedEvents ?: 0}",
                )
            }
        }
    }
}

@Composable
private fun SourceDataViewRow(
    label: String,
    received: String,
    inserted: String,
    ignored: String,
    failed: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                painterResource(R.drawable.ic_time),
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = LocalColors.current.textFieldHint
            )
            Text(
                label, style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SourceDataViewRowLabel("Received:", received)
            SourceDataViewRowLabel("Inserted:", inserted)
        }
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SourceDataViewRowLabel("Ignored:", ignored)
            SourceDataViewRowLabel("Failed:", failed)
        }
    }
}

@Composable
private fun SourceDataViewRowLabel(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label, style = TextStyle(
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                color = LocalColors.current.textFieldHint
            )
        )
        Text(
            value, style = TextStyle(
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

data class EventInfo(val label: String, val count: Int, val icon: Painter)

@Composable
private fun EventsCountCard(info: EventInfo) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${info.count}", style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Icon(
                    info.icon,
                    contentDescription = null,
                    modifier = Modifier.size(25.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                info.label, style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

@Composable
private fun TimeInfo(viewModel: ScoringDashboardViewModel) {
    val dataState by viewModel.dataState.collectAsState()
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.system_uptime), style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = primaryFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    dataState.uptimeInfo.state?.let {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusDot(isOperational = it == "RUNNING")
                            Text(
                                it.lowercase().replaceFirstChar { it -> it.uppercase() },
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = primaryFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                    dataState.uptimeInfo.uptime?.let {
                        Text(
                            it, style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = primaryFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
//                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    Spacer(Modifier.weight(1f))
                    dataState.stats.startTime?.let {
                        TimeLabel(stringResource(R.string.start_time) + ":", it)
                    }
                    dataState.stats.endTime?.let {
                        TimeLabel(stringResource(R.string.end_time) + ":", it)
                    }
                }
            }

            AppFilledButton(modifier = Modifier.fillMaxWidth(), text = "Update Stream Time") {
               viewModel.showTimeDialog.value = true
            }
        }
    }
}

@Composable
private fun TimeLabel(label: String, time: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label, style = TextStyle(
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Spacer(Modifier.weight(1f))
        Text(
            time, style = TextStyle(
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun StatusDot(
    isOperational: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = if (isOperational) Color(0xFF22C55E) else Color(0xFFF43F5E) // green / red
    Box(
        modifier
            .size(10.dp)
            .background(color, CircleShape)
            .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape) // subtle outline
//            .semantics { contentDescription = if (isOperational) "System operational" else "System down" }
    )
}