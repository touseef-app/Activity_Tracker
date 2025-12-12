package com.weatec.weatecportalv3.features.incidents.presentation.close_multiple_incidents


import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.features.drawer.presentation.DrawerController
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.presentation.components.IncidentInfoCard
import com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters.IncidentListFilterViewModel
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun CloseMultipleIncidentsScreen(
    viewModel: CloseMultipleIncidentsViewModel = hiltViewModel(),
    filtersViewModel: IncidentListFilterViewModel,
    onFilterClick: () -> Unit,
    onIncidentClick: (Int) -> Unit = {}
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val filtersState by filtersViewModel.filtersState.collectAsState()

    val scrollToIndex by viewModel.scrollToIndex.collectAsState()
    LaunchedEffect(scrollToIndex) {
        scrollToIndex?.let { index ->
            listState.animateScrollToItem(index + 4)
            viewModel.clearScrollRequest()
        }
    }
    LaunchedEffect(filtersState) {
        if (filtersState.statusesList.isNotEmpty() && viewModel.selectedFilters.value == null) {
            viewModel.presetFilters(filtersState.statusesList)
        }
    }
/*
    LaunchedEffect(Unit) {
        if (viewModel.filterForStatus != null
            && filtersState.statusesList.isNotEmpty()
            && viewModel.selectedFilters.value?.status?.refStatusCd != viewModel.filterForStatus
        ) {
            viewModel.presetFilters(filtersState.statusesList)
        }
    }

    LaunchedEffect(Unit) {
        if (userId != null && filtersState.statusesList.isNotEmpty()) {
            Log.d("MainClass","LaunchedEffect 3 In")
            viewModel.presetFilters(filtersState.statusesList, userId = userId, name = name) // set userId & name when viewing incident from users tab
        }
    }*/

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.closeIncidentUiEvent.collectLatest { event ->
            when (event) {

                is DefaultUiEvent.SuccessWithMessage -> {
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    // Reset filters & fetch all incidents after successful operation
                    viewModel.filterForStatus = "ALL"
                    viewModel.presetFilters(filtersState.statusesList)
                }

                is DefaultUiEvent.Error -> {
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
            if (index == viewModel.incidents.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

//    if (viewModel.showLoader.value && viewModel.offset == 0) {
//        Box(
//            modifier = Modifier.fillMaxSize(),
//            contentAlignment = Alignment.Center
//        ) {
//            Loader()
//        }
//    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.incidents.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No Incidents found",
            icon = painterResource(R.drawable.tab_incident),
            actionTitle = "Reset Filters",
            onRetry = {
                viewModel.presetFilters(filtersState.statusesList)
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                stringResource(
                    id = R.string.close_multiple_incidents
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
                                }, modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_filter), contentDescription = null
                                )
                            }
                        }
                    }
                })
        },
        content = { paddingValues ->
            Column(
                Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens))
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
                ) {
                    item {
                        Text(
                            "Set values to update",
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }

                    item {
                        FormDropdown(
                            modifier = Modifier.fillMaxWidth(),
                            options = filtersState.statusesList,
                            selectedOption = viewModel.status.value,
                            onOptionSelected = {
                                viewModel.status.value = it
                                viewModel.updateButtonState()
                            },
                            getLabel = { it.description ?: "" },
                            label = stringResource(R.string.status) + ":",
                            isLoading = filtersState.statusesState == DataState.Loading,
                            showClearButton = viewModel.status.value != null,
                            onClearDropDown = {
                                viewModel.status.value = null
                                viewModel.updateButtonState()
                            },
                            placeholder = "Select...",
                            validator = null,
                        )
                    }

                    item {
                        FormTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = viewModel.score.value,
                            onValueChange = {
                                viewModel.score.value = it
                                viewModel.updateButtonState()
                            },
                            label = stringResource(R.string.score) + ":",
                            placeholder = stringResource(R.string.enter_score),
                            keyboardType = KeyboardType.Number
                        )
                    }

                    item {
                        FormTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = viewModel.comment.value,
                            onValueChange = {
                                viewModel.comment.value = it
                                viewModel.updateButtonState()
                            },
                            label = stringResource(R.string.add_comment) + ":",
                            placeholder = stringResource(R.string.enter_comment)
                        )
                    }

                    if (PermissionsManager.canViewModule(Module.CloseMultipleIncidents.Update)) {
                        item{
                            AppFilledButton(
                                text = "Update",
                                modifier = Modifier,
                                enabled = viewModel.canUpdate.value,
                            ) {
                                viewModel.closeMultipleIncidents()
                            }
                        }
                    }

                    val list = viewModel.incidents.value
                    items(list) { item ->
                        IncidentInfoCard(item, onClick = onIncidentClick)
                    }

                    item {
                        Spacer(modifier = Modifier.padding(5.dp))
                    }

                    if (viewModel.showLoader.value && viewModel.offset > 0) {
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
            if (viewModel.showLoader.value && viewModel.offset == 0) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
            if (viewModel.closeMultipleIncidentsLoader.value) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {}
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }
        }
    )
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val drawerController = remember(drawerState, scope) {
        DrawerController(drawerState, scope)
    }
    WeatecTheme {
        CompositionLocalProvider(LocalDrawerController provides drawerController) {
            CloseMultipleIncidentsScreen(
                filtersViewModel = hiltViewModel(),
                onFilterClick = {})
        }
    }
}
