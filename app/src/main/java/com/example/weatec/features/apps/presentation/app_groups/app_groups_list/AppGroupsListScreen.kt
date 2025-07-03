package com.example.weatec.features.apps.presentation.app_groups.app_groups_list

import android.R.attr.category
import android.R.attr.visible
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.HeadingWithText
import com.example.weatec.core.presentation.Loader
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.NoContentView
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.presentation.app_groups.add_app_group_dialog.AddAppGroupDialog
import com.example.weatec.features.drawer.presentation.LocalDrawerController
import kotlinx.coroutines.flow.collectLatest


@Composable
fun AppGroupsListScreen(
    viewModel: AppGroupsListViewModel = hiltViewModel(),
    onFilterClick: () -> Unit,
    onBackClick: () -> Unit,
) {

    val drawerController = LocalDrawerController.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var showAddDialog = remember { mutableStateOf(false) }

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
            if (index == viewModel.groups.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    if (viewModel.showLoader.value && viewModel.groups.value.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) {
            Loader()
        }
    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.groups.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No App Groups found",
            icon = painterResource(R.drawable.ic_congregation),
            actionTitle = "Reset Filters",
            onRetry = {
                viewModel.presetFilters()
            })
    }

    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = R.string.app_group_list
            ), leftIcon = painterResource(R.drawable.ic_back), onLeftClick = {
                onBackClick()
            }, rightView = {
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
                    if(PermissionsManager.canViewModule(Module.AppGroup.Store)) {
                        IconButton(
                            {
                                showAddDialog.value = true
                            }, modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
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
            item {
                Spacer(modifier = Modifier.padding(0.dp))
            }

            val apps = viewModel.groups.value
            items(apps) { item ->
                AppGroupCard(item) {

                }
            }

            item {
                Spacer(modifier = Modifier.padding(5.dp))
            }
            if (viewModel.showLoader.value && viewModel.groups.value.isNotEmpty()) {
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

    AnimatedVisibility(
        visible = showAddDialog.value, enter = fadeIn(), exit = fadeOut()
    ) {
        AddAppGroupDialog(onBackClick = {
            showAddDialog.value = false
        }, onCreate = {
            viewModel.presetFilters()
            showAddDialog.value = false
        })
    }
}

@Composable
private fun AppGroupCard(group: AppGroup, onClick: () -> Unit) {
    CustomElevatedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_cards_content)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
        ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
            ) {
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = "ID",
                    text = "${group.id}",
                )
                HeadingWithText(
                    modifier = Modifier.weight(1f),
                    headingText = stringResource(R.string.name),
                    text = group.name ?: "",
                )
            }
        }
    }
//    CustomElevatedCard(
//        modifier = Modifier.fillMaxWidth(),
//        onClick = onClick,
//    ) {
//        Row(
//            modifier = Modifier
//                .padding(dimensionResource(R.dimen.padding_cards_content))
//                .fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components)),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                "${group.id}",
//                style = MaterialTheme.typography.labelSmall,
//                modifier = Modifier
//                    .weight(1f)
//                    .padding(start = dimensionResource(R.dimen.padding_cards_content))
//            )
//            Text(
//                group.name ?: "N/A",
//                style = MaterialTheme.typography.labelSmall,
//                modifier = Modifier.weight(3f)
//            )
//        }
//    }
}