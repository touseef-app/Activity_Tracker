package com.example.weatec.features.scoring_dashboard.presentation.scoring_dashboard

import android.R.attr.contentDescription
import android.R.attr.label
import android.widget.Space
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.ColorType
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.EmptyRecordsView
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.congregation_groups.data.GroupContact
import com.example.weatec.features.congregation_groups.data.GroupUser
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest
import java.sql.Time

@Composable
fun ScoringDashboardScreen(
    viewModel: ScoringDashboardViewModel = hiltViewModel(),
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
//    val dataState by viewModel.dataState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> viewModel.showLoader.value = true

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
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
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            item {
                TimeInfo()
            }

            item {
                val events = listOf<EventInfo?>(
                    EventInfo(
                        "Total Events Today",
                        2456,
                        painterResource(R.drawable.ic_alert)
                    ),
                    EventInfo(
                        "Events (1h)",
                        567,
                        painterResource(R.drawable.ic_alert)
                    ),
                    EventInfo(
                        "Events (6h)",
                        89,
                        painterResource(R.drawable.ic_alert)
                    ),
                    EventInfo(
                        "Total Scored Events",
                        120,
                        painterResource(R.drawable.ic_alert)
                    ),
                    EventInfo(
                        "Scored Events (1h)",
                        667,
                        painterResource(R.drawable.ic_alert)
                    ),
                    EventInfo(
                        "Scored Events (6h)",
                        107,
                        painterResource(R.drawable.ic_alert)
                    ),
                    EventInfo(
                        "Failed Events Today",
                        20,
                        painterResource(R.drawable.ic_alert)
                    ),
                    null, null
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
                DataTabs()
            }

            item {

            }

        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }

}

@Composable
private fun DataTabs() {
    val titles = listOf(
        "Source Data",
        "Lookup Data"
    )
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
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
        when (tabIndex) {
            0 -> {
                DataView("Everaccountable Data")
                DataView("SA Data")
            }

            1 -> {
                LookupDataView("SA1 Lookups")
                LookupDataView("SA2 Lookups")
                LookupDataView("ZVELO Lookups")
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
            LookupDataViewRow("Total (1h)", "665")
            LookupDataViewRow("From API (1h)", "665")
            LookupDataViewRow("From Cache (1h)", "665")
            LookupDataViewRow("Failed (1h)", "665", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun LookupDataViewRow(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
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
                color = color
            )
        )
    }
}

@Composable
private fun DataView(title: String) {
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
                IconButton({}, modifier = Modifier.size(15.dp)) {
                    Icon(
                        painterResource(R.drawable.ic_reload),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            DataViewRow("last Hour", received = "1200", inserted = "1150")
            HorizontalDivider()
            DataViewRow("last 6 Hour", received = "7200", inserted = "7000")
            HorizontalDivider()
            DataViewRow("last Day", received = "28800", inserted = "28000")
        }
    }
}

@Composable
private fun DataViewRow(label: String, received: String, inserted: String) {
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
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Received:", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = LocalColors.current.textFieldHint
                    )
                )
                Text(
                    received, style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Inserted:", style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = LocalColors.current.textFieldHint
                    )
                )
                Text(
                    inserted, style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = primaryFontFamily,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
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
                Icon(info.icon, contentDescription = null, modifier = Modifier.size(25.dp))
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
private fun TimeInfo() {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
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

                    TimeLabel(stringResource(R.string.start_time), "2024-03-07 11:55:00")
                    TimeLabel(stringResource(R.string.end_time), "2024-03-07 11:55:00")
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusDot(isOperational = true)
                        Text(
                            "Operational", style = TextStyle(
                                fontSize = 12.sp,
                                fontFamily = primaryFontFamily,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    Text(
                        "5 days", style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            AppFilledButton(modifier = Modifier.fillMaxWidth(), text = "Update Stream Time") { }
        }
    }
}

@Composable
private fun TimeLabel(label: String, time: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label, style = TextStyle(
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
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