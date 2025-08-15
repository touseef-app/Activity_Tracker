package com.example.weatec.features.incidents.presentation.incident_details_screen

import android.R.attr.data
import android.R.attr.text
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.EmptyRecordsView
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DeviceUsageDialog(
    viewModel: DeviceUsageViewModel = hiltViewModel(),
    deviceId: String,
    eventDate: String,
    onBackClick: () -> Unit = {},
) {

    LaunchedEffect(Unit) {
        viewModel.deviceId = deviceId
        viewModel.eventDate = eventDate
        viewModel.resetList()
    }

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {

        LaunchedEffect(Unit) {
            viewModel.uiEvent.collectLatest { event ->
                when (event) {
                    is DefaultUiEvent.Loading -> {
                        viewModel.showLoader.value = true
                    }

                    is DefaultUiEvent.Success -> {
                        viewModel.showLoader.value = false
                    }

                    is DefaultUiEvent.Error -> {
                        viewModel.showLoader.value = false
//                        Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    }

                    else -> {}
                }
            }
        }

        CustomElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(
                    top = paddingTop,
                    bottom = paddingBottom.times(2.0f) + paddingTop
                ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        stringResource(R.string.device_usage), modifier = Modifier, style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    IconButton(
                        onBackClick,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (viewModel.showLoader.value && viewModel.events.value.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
                    }
                }

                val listState = rememberLazyListState()

                LaunchedEffect(listState) {
                    snapshotFlow {
                        listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                    }.collect { index ->
                        if (index == viewModel.events.value.lastIndex) {
                            viewModel.loadNextPage()
                        }
                    }
                }

                LazyColumn(
//                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                ) {
                    item {}

                    val events = viewModel.events.value
                    if (events.isNotEmpty()) {
                        items(events) { item ->
                            EventCard(item)
                        }
                    } else if (!viewModel.showLoader.value) {
                        item {
                            EmptyRecordsView()
                        }
                    }

                    item {}

                    if (viewModel.showLoader.value && viewModel.events.value.isNotEmpty()) {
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
        }
    }
}

@Composable
private fun EventCard(event: Event) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
        ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.url),
                    text = event.url ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.title),
                    text = event.title ?: "N/A",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.app_name),
                    text = event.appTitle ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.type),
                    text = event.type ?: "N/A",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.score),
                    text = event.score ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.date),
                    text = if (event.eventDate != null) formatDateString(
                        input = event.eventDate,
                        inputFormat = "yyyy-MM-dd'T'HH:mm:ss",
                        outputFormat = AppConstants.DATE_DISPLAY_FORMAT
                    ) else "N/A",
                )
            }
        }
    }
}