package com.weatec.weatecportalv3.features.usage_record.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.LoadingRecordsView
import com.weatec.weatecportalv3.features.usage_record.data.EventLog
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun EventLogsDialog(
    viewModel: EventUsageInfoViewModel,
    onBackClick: () -> Unit = {}
) {

    val dataState by viewModel.dataState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getLogs()
    }

    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
        onDismissRequest = {

        }
    ) {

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
                        stringResource(R.string.event_logs),
                        modifier = Modifier,
                        style = TextStyle(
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

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {}

                    when (dataState.eventLogsState) {
                        DataState.Loading -> item {
                            LoadingRecordsView()
                        }

                        is DataState.Idle -> item {
                            LaunchedEffect(Unit) {
                                viewModel.getLogs()
                            }
                        }

                        DataState.Success -> if (dataState.eventLogs.isEmpty()) {
                            item {
                                EmptyRecordsView()
                            }
                        } else {
                            items(dataState.eventLogs) { item ->
                                LogCard(item)
                            }
                        }

                        else -> {}
                    }

                    item {}
                }
            }
        }
    }
}

@Composable
private fun LogCard(item: EventLog) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {
            HeadingWithText(
                modifier = Modifier,
                headingText = stringResource(R.string.description),
                text = item.description ?: "N/A",
            )

            HeadingWithText(
                modifier = Modifier.weight(1f),
                headingText = stringResource(R.string.created_date),
                text = item.createdDate ?: "N/A",
            )

        }
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun GreetingPreview() {
//    WeatecTheme {
//        EventLogsScreen(
//            onBackClick = {})
//    }
//}