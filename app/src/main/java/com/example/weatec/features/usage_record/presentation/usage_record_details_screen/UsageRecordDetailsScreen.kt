package com.example.weatec.features.usage_record.presentation.usage_record_details_screen

import android.R.attr.textStyle
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.ExperimentalUnitApi
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.devices.data.Device
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.usage_record.data.CategoryInfo
import com.example.weatec.features.usage_record.data.EventLog
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import nl.qrfit.qrfit.composeViews.Loader
import kotlin.math.roundToInt

@Composable
fun UsageRecordDetailsScreen(
    viewModel: UsageRecordDetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onGoToDeviceClick: (Int) -> Unit = {},
    onGoToUserClick: (User) -> Unit = {},
) {

    var showLoader by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val titles = listOf("Rules", "Category Info", "Event Log")
    var tabIndex by remember { mutableIntStateOf(1) }


    val outerScrollState = rememberScrollState()
    val innerScrollState = rememberLazyListState()

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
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
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(top = getStatusBarHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(stringResource(id = R.string.event_details), onLeftClick = {
            onBackClick()
        })
        if (showLoader) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Loader()
            }
        }
        if (!showLoader && viewModel.record.value.eventId != null) {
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
                    Row(
                        modifier = Modifier
                            .padding(dimensionResource(R.dimen.padding_cards_content))
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        HeadingWithText(
                            modifier = Modifier.weight(1f),
                            headingText = stringResource(R.string.url) + ":",
                            text = viewModel.record.value.url ?: "N/A",
                            headingTextStyle = TextStyle(
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }


                InfoCard(viewModel.record.value)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
                ) {
                    AppOutlinedFilledButton(
                        modifier = Modifier.weight(1f), text = stringResource(R.string.go_to_device)
                    ) {
                        onGoToDeviceClick(viewModel.record.value.deviceIdInternal ?: 0)
                    }
                    AppOutlinedFilledButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.go_to_user),
                    ) {
                        onGoToUserClick(User(name = "", type = UserType.USER))
                    }
                }

                Column(
                    modifier = Modifier
                        .height(500.dp)
                        .nestedScroll(nestedScrollConnection)
                ) {

                    TabRow(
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
                                val users = listOf(
                                    EventRule(), EventRule(), EventRule(),
                                )
                                items(users) { item ->
                                    EventRulesCard(
                                        info = item,
                                    )
                                }
                            }

                            1 -> {
                                val users = listOf(
                                    CategoryInfo(), CategoryInfo(), CategoryInfo(),
                                    CategoryInfo(), CategoryInfo(), CategoryInfo(),
                                    CategoryInfo(), CategoryInfo(), CategoryInfo()
                                )
                                items(users) { item ->
                                    CategoryInfoCard(
                                        info = item,
                                    )
                                }
                            }

                            2 -> {
                                val users = listOf(
                                    EventLog(), EventLog()
                                )
                                items(users) { item ->
                                    EventLogCard(
                                        info = item,
                                    )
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

@Composable
private fun CategoryInfoCard(
    modifier: Modifier = Modifier,
    info: CategoryInfo,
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

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.name),
                    text = info.name,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.level),
                    text = info.level,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.original_weight),
                    text = info.originalWeight,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.created_date),
                    text = info.createdAt,
                )
            }

        }
    }
}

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

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.device_source),
                    text = info.description,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.reference),
                    text = info.reference,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.action),
                    text = info.action,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.source),
                    text = info.source,
                )
            }

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.created_date),
                text = info.createdDate,
            )

        }
    }
}

@Composable
private fun EventRulesCard(
    modifier: Modifier = Modifier,
    info: EventRule,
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

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.url_keyword),
                    text = info.url,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.created_date),
                    text = info.createdDate,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.rule_type),
                    text = info.ruleType,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.each_rule_points),
                    text = info.eachRulePoints,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.max_points),
                    text = info.maxPoints,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.total_points),
                    text = info.totalPoints,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.times_seen),
                    text = info.timesSeen,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.points_type),
                    text = info.pointsType,
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.start_time),
                    text = info.startTime,
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.end_time),
                    text = info.endTime,
                )
            }

        }
    }
}

@Composable
private fun InfoCard(record: UsageRecord) {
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

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.user_name) + ":",
                text = record.userName ?: "N/A",
                headingTextStyle = TextStyle(
                    color = MaterialTheme.colorScheme.surfaceVariant
                ),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.app) + ":",
                text = record.extra?.appName ?: "N/A",
                headingTextStyle = TextStyle(
                    color = MaterialTheme.colorScheme.surfaceVariant
                ),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.device) + ":",
                text = record.device ?: "N/A",
                headingTextStyle = TextStyle(
                    color = MaterialTheme.colorScheme.surfaceVariant
                ),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            HorizontalDivider(
                color = LocalColors.current.horizontalDivider, thickness = 1.0.dp
            )

            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.source) + ":",
                text = record.source ?: "N/A",
                headingTextStyle = TextStyle(
                    color = MaterialTheme.colorScheme.surfaceVariant
                ),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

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

@Preview(showBackground = true)
@Composable
private fun UsageRecordListScreenPreview() {

    WeatecTheme {
        UsageRecordDetailsScreen(onBackClick = {}, onGoToDeviceClick = {})

    }
}