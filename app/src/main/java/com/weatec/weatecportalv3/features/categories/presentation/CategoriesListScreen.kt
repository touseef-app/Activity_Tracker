package com.weatec.weatecportalv3.features.categories.presentation


import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.presentation.CustomAlertDialog
import com.weatec.weatecportalv3.core.presentation.NavBar
import com.weatec.weatecportalv3.core.presentation.NoContentView
import com.weatec.weatecportalv3.features.drawer.presentation.DrawerController
import com.weatec.weatecportalv3.features.drawer.presentation.LocalDrawerController
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import kotlinx.coroutines.flow.collectLatest
import com.weatec.weatecportalv3.core.presentation.Loader
import com.weatec.weatecportalv3.core.utils.AppToast

import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.features.categories.presentation.components.CategoryCard

@Composable
fun CategoriesListScreen(
    viewModel: CategoriesListViewModel = hiltViewModel(),
    onFilterClick: () -> Unit,
    onCategoryClick: (Category) -> Unit,
    onAddClick: () -> Unit
) {

    val drawerController = LocalDrawerController.current
    val showDeleteDeviceDialog = remember { mutableStateOf(false) }
    val categoryToDelete = remember { mutableStateOf<Category?>(null) }
    val deleteLoader = remember { mutableStateOf(false) }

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

                is DefaultUiEvent.SuccessWithMessage -> {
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

    LaunchedEffect(Unit) {
        viewModel.deleteUiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    deleteLoader.value = true
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    deleteLoader.value = false
                    AppToast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is DefaultUiEvent.Error -> {
                    deleteLoader.value = false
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
            if (index == viewModel.categories.value.lastIndex) {
                viewModel.loadNextPage()
            }
        }
    }

    AnimatedVisibility(
        visible = (!viewModel.showLoader.value && viewModel.categories.value.isEmpty()),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        NoContentView(
            "No Categories found",
            icon = painterResource(R.drawable.tab_incident),
            actionTitle = "Reset Filters",
            onRetry = {
                viewModel.presetFilters(null)
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NavBar(
                stringResource(
                    id = R.string.categories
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

                        if (PermissionsManager.canViewModule(Module.Categories.Store)) {
                            IconButton(
                                {
                                    onAddClick()
                                },
                                modifier = Modifier.size(30.dp)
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
        },
        content = { paddingValues ->
            LazyColumn(
                state = listState,
                modifier = Modifier.padding(paddingValues).fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_screens)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {
                item { }

                val list = viewModel.categories.value
                items(list) { item ->
                    CategoryCard(
                        item,
                        onClick = {
                            if (PermissionsManager.canViewModule(Module.Categories.View)) {
                                onCategoryClick(item)
                            } else {
                                Toast.makeText(
                                    context,
                                    R.string.access_denied_message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onDeleteClick = {
                            if (PermissionsManager.canViewModule(Module.Categories.Delete)) {
                                categoryToDelete.value = item
                                showDeleteDeviceDialog.value = true
                            } else {
                                Toast.makeText(
                                    context,
                                    R.string.access_denied_message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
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

            if (viewModel.showLoader.value && viewModel.currentPage == 1) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Loader()
                }
            }

            if (deleteLoader.value) {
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

            // Dialog
            if (showDeleteDeviceDialog.value) {
                CustomAlertDialog(
                    title = "Are you sure?",
                    message = "You won't be able to revert this!",
                    actionTitle = "Delete",
                    cancelTitle = "Cancel",
                    actionColor = MaterialTheme.colorScheme.error,
                    onAction = {
                        showDeleteDeviceDialog.value = false
                        categoryToDelete.value?.let { category ->
                            viewModel.deleteCategory(category)
                        }
                    },
                    onCancel = {
                        showDeleteDeviceDialog.value = false
                        categoryToDelete.value = null
                    }
                )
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
            CategoriesListScreen(
//                filtersViewModel = hiltViewModel(),
                onFilterClick = {},
                onCategoryClick = {},
                onAddClick = {})
        }
    }
}
