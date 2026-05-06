package com.weatec.weatecportalv3.features.email_templates.presentation.email_history


import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.EmptyRecordsView
import com.weatec.weatecportalv3.core.presentation.HeadingWithText
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.ProgressDialog
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.core.utils.downloadFile
import com.weatec.weatecportalv3.core.utils.formatDateString
import com.weatec.weatecportalv3.core.utils.observeDownload
import com.weatec.weatecportalv3.core.utils.openPdf
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistory
import com.weatec.weatecportalv3.features.email_templates.data.EmailHistoryStats
import com.weatec.weatecportalv3.features.email_templates.presentation.PreviewEmailTemplateDialog
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.collectLatest


@Composable
fun EmailHistoryListScreen(
    viewModel: EmailHistoryListViewModel = hiltViewModel(),
    onFilterClick: () -> Unit,
    onBackClick: () -> Unit
) {

    val drawerController = LocalDrawerController.current
    val showPreviewDialog = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val listState = rememberLazyListState()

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
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.emailList.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.email_history
            ),
            /*onLeftClick = {
                onBackClick()
            },*/ leftIcon = painterResource(R.drawable.hamburger), onLeftClick = {
                drawerController.open()
            },
            rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    val badge = viewModel.selectedFilters.value?.appliedFiltersCount()
                    BadgedBox(
                        badge = {
                            if (badge != null && badge > 0) {
                                Badge(
                                    containerColor = Color.Red, contentColor = Color.White
                                ) {
                                    Text("$badge")
                                }
                            }
                        }) {
                        IconButton(
                            {
                                onFilterClick()
                            }, modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_filter), contentDescription = null
                            )
                        }
                    }
                }
            }
        )

        Column(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_screens)),
//            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item {
                    Spacer(modifier = Modifier.padding(0.dp))
                }
                item {
                    StatsCard(viewModel.emailHistoryStats.value)
                }
                val emailTemplatesList = viewModel.emailList.value
                if (emailTemplatesList.isNotEmpty()) {
                    items(emailTemplatesList) { item ->
                        EmailTemplateCard(
                            context,
                            item,
                            onClick = {
                                viewModel.selectedTemplate.value = item
                                showPreviewDialog.value = true
                            }
                        )
                    }
                } else if (!viewModel.showLoader.value && emailTemplatesList.isEmpty()) {
                    item {
                        EmptyRecordsView()
                    }
                }

                item {
                    Spacer(modifier = Modifier.padding(5.dp))
                }
                if (viewModel.showLoader.value && viewModel.emailList.value.isNotEmpty()) {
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

    if (viewModel.showLoader.value && viewModel.emailList.value.isEmpty()) {
        ProgressDialog()
    }
    if (showPreviewDialog.value) {
        PreviewEmailTemplateDialog(
            html = viewModel.selectedTemplate.value?.body ?: "",
            onBackClick = {
                viewModel.selectedTemplate.value = null
                showPreviewDialog.value = false
            }
        )
    }

}

@Composable
private fun EmailTemplateCard(
    context: Context,
    data: EmailHistory,
    onClick: () -> Unit,
) {
    var isDownloading by remember { mutableStateOf(false) }

    CustomElevatedCard(onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_cards_content))
                .padding(vertical = dimensionResource(R.dimen.padding_cards_content)),
        ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.recipient),
                    text = data.recipient ?: "N/A",
                )
                if (data.attachmentPath != null){
                    if (isDownloading){
                        Box(
                            modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center
                        ) {
                            Loader()
                        }
                    } else{
                        Image(
                            painterResource(R.drawable.ic_download),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .size(30.dp)
                                .clickable(onClick = {
                                    isDownloading = true
                                    val downloadId = downloadFile(
                                        context = context,
                                        fileUrl = data.attachmentPath,
                                        fileName = data.recipient ?: "email_history"
                                    )

                                    observeDownload(
                                        context = context,
                                        downloadId = downloadId,
                                        onCompleted = { uri ->
                                            isDownloading = false
                                            openPdf(uri, context)
                                                      },
                                        onFailed = { isDownloading = false },
                                    )
                                }),
                        )
                    }
                }
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.status),
                    text = data.status ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.emails_sent),
                    text = "${data.batch}",
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.subject),
                    text = data.subject ?: "N/A",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.date),
                    text = if (data.createdAt != null) formatDateString(
                        data.createdAt, outputFormat = "MMM dd yyyy"
                    ) else "N/A",
                )
            }
        }
    }
}

@Composable
private fun StatsCard(emailHistoryStats: EmailHistoryStats?) {

    CustomElevatedCard {
        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_5))
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.sent_today),
                    text = emailHistoryStats?.sentToday?.toString() ?: "-",
                    headingTextStyle = TextStyle(
                        textAlign = TextAlign.Center
                    ),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center
                    )
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.failed_today),
                    text = emailHistoryStats?.failedToday?.toString() ?: "-",
                    headingTextStyle = TextStyle(
                        textAlign = TextAlign.Center
                    ),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.sent_this_week),
                    text = emailHistoryStats?.sentWeek?.toString() ?: "-",
                    headingTextStyle = TextStyle(
                        textAlign = TextAlign.Center
                    ),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center
                    )
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.failed_this_week),
                    text = emailHistoryStats?.failedWeek?.toString() ?: "-",
                    headingTextStyle = TextStyle(
                        textAlign = TextAlign.Center
                    ),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
    }
}

