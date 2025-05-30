package com.example.weatec.features.usage_record.presentation.usage_record_list_screen

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.CustomElevatedCard
//import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.IconAndTextRow
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.core.utils.AppConstants
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.core.utils.formatDateString
import com.example.weatec.core.utils.getStatusBarHeight
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.presentation.usage_record_filter_screen.UsageRecordFilterViewModel
import com.example.weatec.ui.theme.LocalColors
import kotlinx.coroutines.flow.collectLatest
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun UsageRecordListScreen(
    viewModel: UsageRecordListViewModel,
    filtersViewModel: UsageRecordFilterViewModel,
    onFilterClick: () -> Unit,
    onRecordClick: (UsageRecord) -> Unit
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val filtersState by filtersViewModel.filtersState.collectAsState()

    LaunchedEffect(filtersState) {
        if (!filtersState.sourcesList.isEmpty() && viewModel.selectedFilters.value == null) {
            viewModel.presetFilters(filtersState.sourcesList)
        }
    }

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
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { index ->
            if (index == viewModel.records.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.currentPage == 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.records.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No Records found",
            icon = painterResource(R.drawable.tab_usage),
            actionTitle = "Reset Filters",
            onRetry =  {
                viewModel.presetFilters(filtersState.sourcesList)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            ,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.usage_records
            ),
            leftIcon = painterResource(R.drawable.hamburger),
            onLeftClick = {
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
                    val badge = viewModel.selectedFilters.value?.appliedFiltersCount() ?: 0
                    BadgedBox(
                        badge = {
                            if (badge > 0) {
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
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_filter),
                                contentDescription = null
                            )
                        }
                    }
                }
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            items(viewModel.records.value) { item ->
                UserRecordCard(item) {
                    onRecordClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }

            if (viewModel.showLoader.value && viewModel.currentPage > 1) {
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

@Composable
fun UserRecordCard(usageRecord: UsageRecord, onClick: () -> Unit) {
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
            Row(
                modifier = Modifier.drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = usageRecord.title ?: "",
                    icon = null,
                    textStyle = TextStyle(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 2
                )
                IconAndTextRow(
                    modifier = Modifier,
                    text = usageRecord.score ?: "",
                    icon = painterResource(id = R.drawable.ic_flag),
                    tint = MaterialTheme.colorScheme.onSurface,
                    textStyle = TextStyle(
                        color = LocalColors.current.textFieldHint
                    ),
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Name",
                    text = usageRecord.extra?.appName ?: "N/A",
                    )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "App Package Name",
                    text = usageRecord.extra?.appPackageName ?: "N/A",
                    )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons)),
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Type",
                    text = usageRecord.type ?: "",
                    )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "Unscorable",
                    text = usageRecord.unScoreAble ?: "",
                    )
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HeadingWithText(
                modifier = Modifier.fillMaxWidth(),
                headingText = "URL",
                text = usageRecord.url ?: "N/A",
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_between_form_components)))

            HorizontalDivider(
                modifier = Modifier
                    .padding(horizontal = 2.dp),
                color = LocalColors.current.horizontalDivider,
                thickness = 1.0.dp
            )

//            Spacer(Modifier.height(dimensionResource(R.dimen.padding_10)))
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = usageRecord.userName ?: "",
                    icon = painterResource(R.drawable.ic_name),
                )
                IconAndTextRow(
                    modifier = Modifier.weight(1f),
                    text = if (usageRecord.createdAt != null) formatDateString(usageRecord.createdAt, outputFormat = AppConstants.DATE_DISPLAY_FORMAT) else "N/A",
                    icon = painterResource(R.drawable.ic_clock),
                )
            }
        }
    }
}



//@Preview(showBackground = true)
//@Composable
//private fun UsageRecordListScreenPreview() {
//    val drawerState = rememberDrawerState(DrawerValue.Closed)
//    val scope = rememberCoroutineScope()
//    val drawerController = remember(drawerState, scope) {
//        DrawerController(drawerState, scope)
//    }
//    WeatecTheme {
//        CompositionLocalProvider(LocalDrawerController provides drawerController) {
//            UsageRecordListScreen(filtersViewModel = UsageRecordFilterViewModel(), onFilterClick =  {}, onRecordClick = {})
//        }
//    }
//}