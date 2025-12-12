package com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_list_screen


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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
//import com.example.weatec.core.presentation.IconWithText
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.presentation.usage_record_filter_screen.UsageRecordFilterViewModel
import kotlinx.coroutines.flow.collectLatest
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.usage_record.presentation.components.UsageRecordCard

@Composable
fun UsageRecordListScreen(
    viewModel: UsageRecordListViewModel,
    filtersViewModel: UsageRecordFilterViewModel,
    onFilterClick: () -> Unit,
    onRecordClick: (Event) -> Unit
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
            if (index == viewModel.records.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.records.value.isEmpty()) {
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
            onRetry = {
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
                UsageRecordCard(item) {
                    onRecordClick(item)
                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }

            if (viewModel.showLoader.value && viewModel.records.value.isNotEmpty()) {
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