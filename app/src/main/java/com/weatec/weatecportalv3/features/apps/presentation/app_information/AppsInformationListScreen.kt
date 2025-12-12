package com.weatec.weatecportalv3.features.apps.presentation.app_information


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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppDropdown
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.presentation.apps_list_screen.AppsListViewModel
import com.weatec.weatecportalv3.features.apps.presentation.components.AppInfoCard
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.CommonDataViewModel
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppsInformationListScreen(
    viewModel: AppsListViewModel = hiltViewModel(),
    commonDataViewModel: CommonDataViewModel,
    onFilterClick: () -> Unit,
    onBackClick: () -> Unit = {},
) {

    val drawerController = LocalDrawerController.current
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
            if (index == viewModel.apps.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.apps.value.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.apps.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No Apps found",
            icon = painterResource(R.drawable.drawer_apps),
            actionTitle = "Reset Filters",
            onRetry = {
                viewModel.presetFilters()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.app_information
            ),
            leftIcon = if (viewModel.isShowingUserAppList || viewModel.isShowingNewAppList) painterResource(
                R.drawable.ic_back
            ) else painterResource(
                R.drawable.hamburger
            ),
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
                    val badge = viewModel.selectedFilters.value.appliedFiltersCount()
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

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }

            if (viewModel.isShowingNewAppList && viewModel.totalRecords != null) {
                item {
                    Text(
                        "${viewModel.totalRecords} Apps need categorizing",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp
                    )
                }
            }

            val apps = viewModel.apps.value
            items(apps) { item ->
                AppInfoCard(item, viewModel.isShowingUserAppList, commonDataViewModel, onClick = null)
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
            if (viewModel.showLoader.value && viewModel.apps.value.isNotEmpty()) {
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