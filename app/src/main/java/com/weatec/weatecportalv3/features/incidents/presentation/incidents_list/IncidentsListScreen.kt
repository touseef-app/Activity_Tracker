package com.weatec.weatecportalv3.features.incidents.presentation.incidents_list


import android.widget.Toast
import androidx.annotation.DrawableRes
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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.features.drawer.presentation.DrawerController
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.presentation.components.IncidentInfoCard
import com.weatec.weatecportalv3.features.incidents.presentation.incident_list_filters.IncidentListFilterViewModel
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.devices.data.DeviceType

@Composable
fun IncidentsListScreen(
    viewModel: IncidentsListViewModel = hiltViewModel(),
    filtersViewModel: IncidentListFilterViewModel,
    userId: Int? = null,
    name: String? = null,
    onFilterClick: () -> Unit,
    onIncidentClick: (Incident) -> Unit
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val filtersState by filtersViewModel.filtersState.collectAsState()

    LaunchedEffect(filtersState) {
        if (filtersState.statusesList.isNotEmpty() && viewModel.selectedFilters.value == null /*&& userId == null*/) {
            viewModel.presetFilters(filtersState.statusesList, userId = userId, name = name)
        }
    }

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
            viewModel.presetFilters(filtersState.statusesList, userId = userId, name = name) // set userId & name when viewing incident from users tab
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
            if (index == viewModel.incidents.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    val scrollToIndex by viewModel.scrollToIndex.collectAsState()
    LaunchedEffect(scrollToIndex) {
        scrollToIndex?.let { index ->
            listState.animateScrollToItem(index)
            viewModel.clearScrollRequest()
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

    Column(
        modifier = Modifier
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = if (viewModel.userId != null) R.string.my_incidents else R.string.incidents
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

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {
            item {}

            val list = viewModel.incidents.value
            items(list) { item ->
                IncidentInfoCard(item, getDeviceIcon(item, viewModel.devicesList.value)) {
                    if ((viewModel.userId != null && PermissionsManager.canViewModule(Module.MyIncidents.View)) || PermissionsManager.canViewModule(
                            Module.LocalIncidents.View
                        )
                    ) {
                        onIncidentClick(item)
                    } else {
                        AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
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
}

@DrawableRes
private fun getDeviceIcon(incident: Incident, deviceTypes: List<DeviceType>): Int {
    val type = deviceTypes.firstOrNull { it.typeId == incident.deviceCategoryTypeNr }
    return if (type?.name?.contains("Phone") == true) {
        R.drawable.ic_mobile
    } else {
        R.drawable.tab_devices
    }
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
            IncidentsListScreen(
                filtersViewModel = hiltViewModel(),
                onFilterClick = {},
                onIncidentClick = {})
        }
    }
}