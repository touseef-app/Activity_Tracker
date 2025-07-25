package com.example.weatec.features.reports.presentation.alternate_incident_notification

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.features.contacts.presentation.components.ContactInfoCard
import com.example.weatec.features.reports.data.ReviewedIncident
import com.example.weatec.features.reports.data.SystemReportData
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun AlternateIncidentScreen(
    viewModel: AlternateIncidentViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val viewState by viewModel.alternateIncidentReportState.collectAsState()
//    val listState = rememberLazyListState()


    LaunchedEffect(Unit) {

        snapshotFlow { viewState.contactsState }
            .collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        viewModel.showLoader.value = true
                    }
                    is DataState.Success -> { viewModel.showLoader.value = false }
                    is DataState.Error -> {
                        viewModel.showLoader.value = false
                        Toast.makeText(context, dataState.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {}
                }
            }
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(stringResource(
                id = R.string.alternate_incident_notification
            ), onLeftClick = {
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

                item {
                    AnimatedVisibility(
                        visible = (!viewModel.showLoader.value && viewState.contactsData.isEmpty()),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        NoContentView(
                            "There are no records to display",
                            icon = painterResource(R.drawable.tab_incident),)
                    }
                }

                items(viewState.contactsData) { item ->
                    ContactInfoCard(item, showingFromReport = true){}
                }

            }
        }
    )


    if (viewModel.showLoader.value && viewState.contactsData.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

}

@Composable
fun ContactCard(data: SystemReportData, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Month",
                    text = data.month ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Users",
                    text = data.users ?: "N/A",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Devices",
                    text = data.devices ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "UsageTotal",
                    text = data.usageTotal ?: "N/A",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Phone Devices",
                    text = data.phoneDevices ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Incdt/Month",
                    text = data.incidents.toString() ?: "N/A",
                )
            }

            Row {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Percent",
                    text = String.format("%.4f", data.percent)+"%",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Send to Local",
                    text = data.sentToLocal ?: "N/A",
                )
            }


        }
    }
}


