package com.example.weatec.features.reports.presentation.alternate_incident_notification

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.features.contacts.presentation.components.ContactInfoCard

@Composable
fun AlternateIncidentScreen(
    viewModel: AlternateIncidentViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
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

            Column(Modifier.padding(paddingValues).fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.padding_screens))){
                LazyColumn(
                    modifier = Modifier
                        .weight(1f),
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
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                    items(viewState.contactsData) { item ->
                        ContactInfoCard(item, showingFromReport = true) {}
                    }

                }

                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    TonalButton(
                        modifier = Modifier.weight(1f).height(dimensionResource(id = R.dimen.button_large_height)),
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
                                    modifier = Modifier.size(20.dp), color = Color.White
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd,
                        isEnabled = !viewModel.showPdfLoader.value
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                viewModel.exportPdf(
                                    context,
                                    viewState.contactsData,
                                    fileName = "alternate_incident_notification_report",
                                    title = "Alternate Incident Report",
                                    dateRange = "",
                                    headers = listOf(
                                        "Full Name",
                                        "Address",
                                        "City",
                                        "Email",
                                        "Secondary Email",
                                        "Phone",
                                        "Cell",
                                        "Alt Notification",
                                    ),
                                    includeHeaders = true
                                ){ item ->
                                    mapOf(
                                        "Full Name" to item.name,
                                        "Address" to item.address,
                                        "City" to item.city,
                                        "Email" to item.email,
                                        "Secondary Email" to item.alternateEmail,
                                        "Phone" to item.phone,
                                        "Cell" to item.cell,
                                        "Alt Notification" to item.smsAlertYN,
                                    )
                                }
                            }
                        }
                    }

                    /*AppOutlinedFilledButton(
                        text = "Pdf",
                    ) {
                        exportPdfFile(
                            context,
                            viewState.contactsData,
                            fileName = "alternate_incident_notification_report",
                            title = "Alternate Incident Report",
                            dateRange = "",
                            headers = listOf(
                                "Full Name",
                                "Address",
                                "City",
                                "Email",
                                "Secondary Email",
                                "Phone",
                                "Cell",
                                "Alt Notification",
                            ),
                            includeHeaders = true
                        ){ item ->
                            mapOf(
                                "Full Name" to item.name,
                                "Address" to item.address,
                                "City" to item.city,
                                "Email" to item.email,
                                "Secondary Email" to item.alternateEmail,
                                "Phone" to item.phone,
                                "Cell" to item.cell,
                                "Alt Notification" to item.smsAlertYN,
                            )
                        }
                    }*/

                    AppOutlinedFilledButton(
                        text = "Excel",
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                exportExcelFile(
                                    context = context,
                                    data = viewState.contactsData,
                                    headers = listOf(
                                        "Full Name",
                                        "Address",
                                        "City",
                                        "Email",
                                        "Secondary Email",
                                        "Phone",
                                        "Cell",
                                        "Alt Notification",
                                    ),
                                    fileName = "alternate_incident_notification_report",
                                    sheetName = "Alternate Incident Notification Report",
                                    includeHeaders = true
                                ) { item ->
                                    mapOf(
                                        "Full Name" to item.name,
                                        "Address" to item.address,
                                        "City" to item.city,
                                        "Email" to item.email,
                                        "Secondary Email" to item.alternateEmail,
                                        "Phone" to item.phone,
                                        "Cell" to item.cell,
                                        "Alt Notification" to item.smsAlertYN,
                                    )
                                }
                            }
                        }
                    }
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

