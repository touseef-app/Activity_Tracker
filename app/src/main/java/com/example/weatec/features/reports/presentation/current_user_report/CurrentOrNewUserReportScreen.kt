package com.example.weatec.features.reports.presentation.current_user_report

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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.presentation.TonalButton
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.checkAndRequestStoragePermission
import com.example.weatec.core.utils.exportExcelFile
import com.example.weatec.features.reports.data.CurrentUserReportData

@Composable
fun CurrentOrNewUserReportScreen(
    viewModel: CurrentOrNewUserReportViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
) {

    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val viewState by viewModel.currentUserReportState.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            index?.let {
                if (index > 2 && (index - 2) == viewState.currentOrNewUserReportData.lastIndex) {
                    viewModel.loadNextPage()
                }
            }
        }
    }

    LaunchedEffect(Unit) {

        snapshotFlow { viewState.dataState }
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
                id =
                    if(viewModel.isNewUserReport.value) R.string.new_user_report
                    else R.string.current_user_report
            ), onLeftClick = {
                onBackClick()
            })
        },
        content = { paddingValues ->

            Column(
                Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens))
            ){
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {

                    item {}

                    item {
                        AnimatedVisibility(
                            visible = (!viewModel.showLoader.value && viewState.currentOrNewUserReportData.isEmpty()),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            NoContentView(
                                "No data found",
                                icon = painterResource(R.drawable.tab_incident),
                            )
                        }
                    }

                    items(viewState.currentOrNewUserReportData) { item ->
                        UserReportCard(viewModel.isNewUserReport.value, item, {})
                    }

                    if (viewModel.showLoader.value && viewState.currentOrNewUserReportData.isNotEmpty()) {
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

                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TonalButton(
                        modifier = Modifier
                            .weight(1f)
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
                                    modifier = Modifier.size(20.dp), color = Color.White
                                )
                            }
                        }, iconAlignment = Alignment.CenterEnd
                    ) {
                        activity?.let {
                            if (checkAndRequestStoragePermission(activity)) {
                                viewModel.exportPdf(
                                    context,
                                    viewState.currentOrNewUserReportData,
                                    fileName = if (viewModel.getReportRequest.code == "districtGroupUserReport") "current_user_report" else "new_user_report",
                                    title = if (viewModel.getReportRequest.code == "districtGroupUserReport") "Current User Report" else "New User Report",
                                    dateRange = "",
                                    headers = listOf(
                                        "Full Name",
                                        "Company",
                                        "Email",
                                        "Phone",
                                        "Congregation",
                                        "Device Count",
                                    ),
                                    includeHeaders = true
                                ) { item ->
                                    mapOf(
                                        "Full Name" to item.name,
                                        "Company" to item.companyName,
                                        "Email" to item.email,
                                        "Phone" to item.phone,
                                        "Congregation" to item.userCongregation,
                                        "Device Count" to item.deviceCount,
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
                            viewState.currentOrNewUserReportData,
                            fileName = if(viewModel.getReportRequest.code == "districtGroupUserReport") "current_user_report" else "new_user_report",
                            title = if(viewModel.getReportRequest.code == "districtGroupUserReport") "Current User Report" else "New User Report",
                            dateRange = "",
                            headers = listOf(
                                "Full Name",
                                "Company",
                                "Email",
                                "Phone",
                                "Congregation",
                                "Device Count",
                            ),
                            includeHeaders = true
                        ){ item ->
                            mapOf(
                                "Full Name" to item.name,
                                "Company" to item.companyName,
                                "Email" to item.email,
                                "Phone" to item.phone,
                                "Congregation" to item.userCongregation,
                                "Device Count" to item.deviceCount,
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
                                    data = viewState.currentOrNewUserReportData,
                                    headers = listOf(
                                        "Full Name",
                                        "Company",
                                        "Email",
                                        "Phone",
                                        "Congregation",
                                        "Device Count",
                                    ),
                                    fileName = if(viewModel.getReportRequest.code == "districtGroupUserReport") "current_user_report" else "new_user_report",
                                    sheetName = if(viewModel.getReportRequest.code == "districtGroupUserReport") "Current User Report" else "New User Report",
                                    includeHeaders = true
                                ) { item ->
                                    mapOf(
                                        "Full Name" to item.name,
                                        "Company" to item.companyName,
                                        "Email" to item.email,
                                        "Phone" to item.phone,
                                        "Congregation" to item.userCongregation,
                                        "Device Count" to item.deviceCount,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )


    if (viewModel.showLoader.value && viewState.currentOrNewUserReportData.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

}

@Composable
fun UserReportCard(isNewUserReport: Boolean, userReport: CurrentUserReportData, onClick: () -> Unit) {
    CustomElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 2.dp,
                    horizontal = dimensionResource(R.dimen.padding_cards_content)
                ),
        ) {
            IconAndTextRow(
                text = userReport.name ?: "",
                icon = painterResource(R.drawable.ic_name),
                border = SideBorder.BOTTOM
            )

            IconAndTextRow(
                text = userReport.companyName ?: "",
                icon = painterResource(R.drawable.ic_company),
            )

            if (!isNewUserReport) {
                IconAndTextRow(
                    text = userReport.email ?: "",
                    icon = painterResource(R.drawable.ic_email),
                )

                IconAndTextRow(
                    modifier = Modifier.fillMaxWidth(),
                    text = userReport.phone ?: "",
                    icon = painterResource(R.drawable.ic_call),
                    border = SideBorder.BOTTOM
                )
            } else{
                IconAndTextRow(
                    modifier = Modifier,
                    text = userReport.address ?: "",
                    icon = painterResource(R.drawable.ic_location),
                    border = SideBorder.BOTTOM
                )
            }

            Row(Modifier.padding(top = 10.dp)){
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Congregation",
                    text = userReport.userCongregation ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Device Count",
                    text = userReport.deviceCount.toString(),
                )
            }

        }
    }
}

