package com.weatec.weatecportalv3.features.scoring_dashboard.presentation.scoring_dashboard

import android.icu.util.TimeZone
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.DatePickerTextField
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.GroupedBarChart
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.data.IncidentListFilters
import com.weatec.weatecportalv3.features.scoring_dashboard.data.LookupData
import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardHorizonStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.Stats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.TimeStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.Workload
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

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
                        dataState.stats.stats?.all?.today?.totalEventsFetched ?: 0,
                        painterResource(R.drawable.ic_stats_check)
                    ),
                    EventInfo(
                        "Received (6h)",
                        dataState.stats.stats?.all?.last6Hours?.totalEventsFetched ?: 0,
                        painterResource(R.drawable.ic_stat_wave)
                    ),
                    EventInfo(
                        "Scored Today",
                        dataState.stats.stats?.all?.today?.totalInsertedEvents ?: 0,
                        painterResource(R.drawable.ic_stats_check)
                    ),
                    EventInfo(
                        "Scored (6h)",
                        dataState.stats.stats?.all?.last6Hours?.totalInsertedEvents ?: 0,
                        painterResource(R.drawable.ic_stat_wave)
                    ),
                    EventInfo(
                        "Ignored today",
                        dataState.stats.stats?.all?.today?.ignoredEvents ?: 0,
                        painterResource(R.drawable.ic_stat_fail)
                    ),
                    EventInfo(
                        "Failed Today",
                        dataState.stats.stats?.all?.today?.failedEvents ?: 0,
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
        "Queue Data", "Event Data", "Source Data", "Lookup Data"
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
                dataState.horizonStats?.let{
                    QueueDataView(it)
                }
            }

            1 -> {
                dataState.stats.stats?.all?.last1Hour?.let {
                    EventDataView("Last 1 Hour", it)
                }
                dataState.stats.stats?.all?.last24Hours?.let {
                    EventDataView("Last 24 Hours", it)
                }
            }

            2 -> {
                dataState.stats.stats?.everAccountable?.let { stats ->
                    SourceDataView("Everaccountable Data", stats)
                }
                dataState.stats.stats?.sa?.let { stats ->
                    SourceDataView("SA Data", stats)
                }
            }

            3 -> {
                LookupDataView(
                    "SA1 Lookups",
                    LookupData(
                        total = dataState.stats.stats?.all?.last1Hour?.totalSa1,
                        fromApi = dataState.stats.stats?.all?.last1Hour?.categorizationSa1Success,
                        fromCache = dataState.stats.stats?.all?.last1Hour?.categorizationDbSa1Success,
                        failed = dataState.stats.stats?.all?.last1Hour?.categorizationSa1Failed
                    ),
                    LookupData(
                        total = dataState.stats.stats?.all?.last24Hours?.totalSa1,
                        fromApi = dataState.stats.stats?.all?.last24Hours?.categorizationSa1Success,
                        fromCache = dataState.stats.stats?.all?.last24Hours?.categorizationDbSa1Success,
                        failed = dataState.stats.stats?.all?.last24Hours?.categorizationSa1Failed
                    )
                )
                LookupDataView(
                    "SA2 Lookups",
                    LookupData(
                        total = dataState.stats.stats?.all?.last1Hour?.totalSa2,
                        fromApi = dataState.stats.stats?.all?.last1Hour?.categorizationSa2Success,
                        fromCache = dataState.stats.stats?.all?.last1Hour?.categorizationDbSa2Success,
                        failed = dataState.stats.stats?.all?.last1Hour?.categorizationSa2Failed
                    ),
                    LookupData(
                        total = dataState.stats.stats?.all?.last24Hours?.totalSa2,
                        fromApi = dataState.stats.stats?.all?.last24Hours?.categorizationSa2Success,
                        fromCache = dataState.stats.stats?.all?.last24Hours?.categorizationDbSa2Success,
                        failed = dataState.stats.stats?.all?.last24Hours?.categorizationSa2Failed
                    )
                )
                LookupDataView(
                    "ZVELO Lookups",
                    LookupData(
                        total = dataState.stats.stats?.all?.last1Hour?.totalZevelo,
                        fromApi = dataState.stats.stats?.all?.last1Hour?.categorizationZeveloSuccess,
                        fromCache = dataState.stats.stats?.all?.last1Hour?.categorizationDbZeveloSuccess,
                        failed = dataState.stats.stats?.all?.last1Hour?.categorizationZeveloFailed
                    ),
                    LookupData(
                        total = dataState.stats.stats?.all?.last24Hours?.totalZevelo,
                        fromApi = dataState.stats.stats?.all?.last24Hours?.categorizationZeveloSuccess,
                        fromCache = dataState.stats.stats?.all?.last24Hours?.categorizationDbZeveloSuccess,
                        failed = dataState.stats.stats?.all?.last24Hours?.categorizationZeveloFailed
                    )
                )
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
private fun LookupDataView(title: String, lookupLast1Hr: LookupData?, lookupLast24Hr: LookupData?) {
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
            lookupLast1Hr?.let { data ->

                Text(
                    "Last 1 Hour", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                LookupDataViewRow("Total", data.total.toString())
                LookupDataViewRow("From API", data.fromApi.toString())
                LookupDataViewRow("From Cache", data.fromCache.toString())
                LookupDataViewRow("Failed", data.failed.toString(), color = MaterialTheme.colorScheme.error)
            }

            lookupLast24Hr?.let { data ->

                Text(
                    "Last 24 Hours", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                LookupDataViewRow("Total", data.total.toString())
                LookupDataViewRow("From API", data.fromApi.toString())
                LookupDataViewRow("From Cache", data.fromCache.toString())
                LookupDataViewRow("Failed", data.failed.toString(), color = MaterialTheme.colorScheme.error)
            }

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
private fun QueueDataView(stats: ScoringDashboardHorizonStats) {
    val tintColor = MaterialTheme.colorScheme.onSurface
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.jobs_per_minute),
                    text = stats.stats?.jobsPerMinute?.toString() ?: "-",
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    )
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.jobs_past_hour),
                    text = stats.stats?.jobsPerHour?.toString() ?: "-",
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    )
                )
            }
            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.failed_jobs),
                    text = stats.stats?.failedJobs?.toString() ?: "-",
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    )
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.failed_jobs_past_7_days),
                    text = stats.stats?.failedJobsPast7Days?.total?.toString() ?: "-",
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    )
                )
            }

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.total_processes),
                text = stats.stats?.processes?.toString() ?: "-",
                textStyle = TextStyle(
                    fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                )
            )

            HorizontalDivider()

            WorkloadView("Current Workload", stats.workload)
        }
    }
}


@Composable
private fun WorkloadView(title: String, workLoad: List<Workload>?) {

        Column(
            modifier = Modifier
                .fillMaxWidth(),
//                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            Text(
                title, style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Queue", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                     "Jobs", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Processes", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                     "Wait", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            workLoad?.forEach { data ->
                WorkloadViewRow(
                    label = data.name,
                    jobs = data.length,
                    process = data.processes,
                    wait = data.wait
                )
            }
        }

}

@Composable
private fun WorkloadViewRow(
    label: String?,
    jobs: Int?,
    process: Int?,
    wait: Int?
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                label ?: "-", style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                jobs?.toString() ?: "-", style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.weight(1f)
            )

            Text(
                process?.toString() ?: "-", style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                wait?.toString() ?: "-", style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.weight(1f)
            )


        }
        /*Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {

            jobs?.let {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Jobs:",
                    text = it.toString(),
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    )
                )
            }
            process?.let {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Process:",
                    text = it.toString(),
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    )
                )
            }
            wait?.let {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Wait:",
                    text = it.toString(),
                    textStyle = TextStyle(
                        fontFamily = primaryFontFamily, fontSize = 14.sp, color = tintColor
                    )
                )
            }
        }*/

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
private fun SourceDataView(title: String, stats: Stats) {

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
            stats.last1Hour?.let {
                SourceDataViewRow(
                    "Last Hour",
                    received = "${it.totalEventsFetched ?: 0}",
                    inserted = "${it.totalInsertedEvents ?: 0}",
                    ignored = "${it.ignoredEvents ?: 0}",
                    failed = "${it.failedEvents ?: 0}",
                )
                HorizontalDivider()
            }
            stats.today?.let {
                SourceDataViewRow(
                    "Today",
                    received = "${it.totalEventsFetched ?: 0}",
                    inserted = "${it.totalInsertedEvents ?: 0}",
                    ignored = "${it.ignoredEvents ?: 0}",
                    failed = "${it.failedEvents ?: 0}",
                )
                HorizontalDivider()
            }
            stats.yesterday?.let {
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