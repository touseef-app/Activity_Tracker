package com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_details_screen


import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppOutlinedFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.LoadingRecordsView
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.utils.AppConstants
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.features.incidents.di.IncidentUsageInfoViewModelFactoryEntryPoint
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.presentation.components.CategoryInfoCard
import com.weatec.weatecportalv3.features.usage_record.data.EventLog
import com.weatec.weatecportalv3.features.usage_record.presentation.components.EventRulesCard
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UsageRecordDetailsScreen(
    viewModel: UsageRecordDetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onGoToDeviceClick: (Int) -> Unit = {},
    onGoToUserClick: (User) -> Unit = {},
    onGoToIncidentClick: (Int) -> Unit = {},
) {

    var showLoader by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val titles = listOf("Rules", "Category Info", "Event Log")
    var tabIndex by remember { mutableIntStateOf(0) }

    val dataState by viewModel.dataState.collectAsState()

    val outerScrollState = rememberScrollState()
    val innerScrollState = rememberLazyListState()

    val canViewDevice = PermissionsManager.canViewModule(Module.Devices.View)
    val canViewUser = PermissionsManager.canViewModule(Module.Users.View)

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset, source: NestedScrollSource
            ): Offset {
                return if (available.y < 0) {
                    // Scrolling up — consume by outer scroll first
                    val remaining = outerScrollState.dispatchRawDelta(-available.y)
                    Offset(0f, -remaining)
                } else Offset.Zero
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    showLoader = true
                }

                is DefaultUiEvent.Success -> {
                    showLoader = false
                }

                is DefaultUiEvent.Error -> {
                    showLoader = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.event_details), onLeftClick = {
            onBackClick()
        })
        if (showLoader) {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                Loader()
            }
        }
        if (!showLoader && dataState.record.eventId != null) {

            val factory = remember {
                EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    IncidentUsageInfoViewModelFactoryEntryPoint::class.java
                ).incidentUsageInfoViewModelFactory()
            }

            val infoViewModel = remember(dataState.record.eventId) {
                factory.create(dataState.record)
            }

            val infoDataState by infoViewModel.dataState.collectAsState()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens))
                    .verticalScroll(outerScrollState),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                Spacer(modifier = Modifier)

                CustomElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(dimensionResource(R.dimen.padding_cards_content))
                            .fillMaxWidth(),
                    ) {
                        var isExpanded by remember { mutableStateOf(false) }
                        var isOverflow by remember { mutableStateOf(false) }
                        HeadingWithText(
                            modifier = Modifier,
                            headingText = stringResource(R.string.url) + ":",
                            text = dataState.record.url ?: "N/A",
                            headingTextStyle = TextStyle(
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                            onTextOverflow = {
                                isOverflow = true
                            }
                        )
                        if (isOverflow || isExpanded) {
                            Text(
                                text = if (isExpanded) stringResource(R.string.show_less) else stringResource(
                                    R.string.read_more
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                style = TextStyle(
                                    fontFamily = primaryFontFamily,
                                    fontSize = 12.sp,
                                ),
                                modifier = Modifier
                                    .clickable { isExpanded = !isExpanded }
                                    .padding(top = 4.dp)
                            )
                        }
                    }
                }

                InfoCard(dataState.record)

                if (canViewDevice || canViewUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                    ) {
                        if (canViewDevice) {
                            AppOutlinedFilledButton(
                                modifier = Modifier.weight(1f),
                                text = stringResource(R.string.go_to_device)
                            ) {
                                onGoToDeviceClick(dataState.record.deviceIdInternal ?: 0)
                            }
                        }
                        if (canViewUser) {
                            AppOutlinedFilledButton(
                                modifier = Modifier.weight(1f),
                                text = stringResource(R.string.go_to_user),
                            ) {
                                onGoToUserClick(User(userId = dataState.record.userId))
                            }
                        }
                    }
                } else if (PermissionsManager.canViewModule(Module.MyIncidents.View) && dataState.record.incidentId != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                    ) {
                        AppOutlinedFilledButton(
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.go_to_incident),
                        ) {
                            onGoToIncidentClick(dataState.record.incidentId ?: -1)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .height(550.dp)
                        .nestedScroll(nestedScrollConnection)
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

                    LazyColumn(
                        state = innerScrollState,
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                    ) {
                        item { }
                        when (tabIndex) {
                            0 -> {
                                when (infoDataState.eventRulesState) {
                                    DataState.Loading -> item {
                                        LoadingRecordsView()
                                    }

                                    is DataState.Idle -> item {
                                        LaunchedEffect(Unit) {
                                            infoViewModel.getRules()
                                        }
                                    }

                                    DataState.Success -> if (infoDataState.eventRules.isEmpty()) {
                                        item {
                                            EmptyRecordsView()
                                        }
                                    } else {
                                        items(infoDataState.eventRules) { item ->
                                            EventRulesCard(
                                                info = item,
                                            )
                                        }
                                    }

                                    else -> {}

                                }
                            }

                            1 -> {
                                when (infoDataState.eventCategoriesState) {
                                    DataState.Loading -> item {
                                        LoadingRecordsView()
                                    }

                                    is DataState.Idle -> item {
                                        LaunchedEffect(Unit) {
                                            infoViewModel.getCategories()
                                        }
                                    }

                                    DataState.Success -> if (infoDataState.eventCategories.isEmpty()) {
                                        item {
                                            EmptyRecordsView()
                                        }
                                    } else {
                                        items(infoDataState.eventCategories) { item ->
                                            CategoryInfoCard(
                                                info = item,
                                            )
                                        }
                                    }

                                    else -> {}

                                }
                            }

                            2 -> {
                                when (infoDataState.eventLogsState) {
                                    DataState.Loading -> item {
                                        LoadingRecordsView()
                                    }

                                    is DataState.Idle -> item {
                                        LaunchedEffect(Unit) {
                                            infoViewModel.getLogs()
                                        }
                                    }

                                    DataState.Success -> if (infoDataState.eventLogs.isEmpty()) {
                                        item {
                                            EmptyRecordsView()
                                        }
                                    } else {
                                        items(infoDataState.eventLogs) { item ->
                                            EventLogCard(
                                                info = item,
                                            )
                                        }
                                    }

                                    else -> {}

                                }
                            }
                        }
                        item { }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventLogCard(
    modifier: Modifier = Modifier,
    info: EventLog,
) {
    CustomElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
            ) {
                info.description?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.device_source),
                        text = it,
                    )
                }
                info.reference?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.reference),
                        text = it,
                    )
                }


                info.action?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.action),
                        text = it
                    )
                }
                info.source?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.source),
                        text = it,
                    )
                }
                info.createdDate?.let {
                    HeadingWithText(
                        modifier = Modifier.weight(1f),
                        headingText = stringResource(R.string.created_date),
                        text = formatDateString(
                            it, outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoCard(record: Event) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_cards_content))
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.title) + ":",
                text = record.title ?: "N/A",
                headingTextStyle = TextStyle(
                    color = MaterialTheme.colorScheme.surfaceVariant
                ),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            record.userName?.let {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.user_name) + ":",
                    text = it,
                    headingTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            record.extra?.appTitle?.let {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.app) + ":",
                    text = it,
                    headingTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            record.device?.let {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.device) + ":",
                    text = it,
                    headingTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            HorizontalDivider(
                color = LocalColors.current.horizontalDivider, thickness = 1.0.dp
            )

            record.source?.let {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.source) + ":",
                    text = it,
                    headingTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            record.extra?.appPackageName?.let {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.app_package_name) + ":",
                    text = record.extra?.appPackageName ?: "N/A",
                    headingTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            record.extra?.appPackageName?.let {
                HeadingWithText(
                    modifier = Modifier,
                    headingText = stringResource(R.string.installer_source_name) + ":",
                    text = record.extra?.appPackageName ?: "N/A",
                    headingTextStyle = TextStyle(
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun UsageRecordListScreenPreview() {

    WeatecTheme {
        UsageRecordDetailsScreen(onBackClick = {}, onGoToDeviceClick = {})

    }
}