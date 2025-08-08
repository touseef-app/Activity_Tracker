package com.example.weatec.features.categories.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.weatec.core.domain.state.Module
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.features.categories.data.CategoriesListFilters
import com.example.weatec.features.categories.data.Category
import com.example.weatec.features.categories.presentation.CategoriesListScreen
import com.example.weatec.features.categories.presentation.CategoriesListViewModel
import com.example.weatec.features.categories.presentation.add_category.AddCategoryScreen
import com.example.weatec.features.categories.presentation.category_list_filters.CategoryListFilterViewModel
import com.example.weatec.features.categories.presentation.category_list_filters.CategoryListFiltersScreen
import kotlinx.serialization.json.Json

fun NavGraphBuilder.categoryNavGraph(
    navController: NavHostController
) {
    navigation<CategoryGraph>(startDestination = CategoriesList) {

        composable<CategoriesList> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(CategoriesList)
            }
            val viewModel: CategoriesListViewModel = hiltViewModel(parentEntry)
//            viewModel.presetFilters(null)
            CategoriesListScreen(
                viewModel,
                onFilterClick = { navController.navigate(CategoryListFilter) },
                onCategoryClick = { category ->
                    if (PermissionsManager.canViewModule(Module.Categories.Update)) {
                        navController.navigate(
                            UpdateCategory(
                                category = Json.encodeToString(Category.serializer(), category)
                            )
                        )
                    }
            },
                onAddClick = { navController.navigate(AddCategory) }
            )

        }


        dialog<CategoryListFilter>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false, dismissOnClickOutside = false
            )
        ) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(CategoriesList)
            }
            val viewModel: CategoriesListViewModel = hiltViewModel(parentEntry)
            val filterViewModel: CategoryListFilterViewModel = hiltViewModel(parentEntry)

            CategoryListFiltersScreen(
                filterViewModel,
                viewModel.selectedFilters.value ?: CategoriesListFilters(),
                onActionClick = { filters ->
                    viewModel.updateFilters(filters)
                    navController.popBackStack()
                },
//                onResetFiltersClick = {
//                    viewModel.presetFilters(null)
//                    navController.popBackStack()
//                },
                onCloseClick = {
                    navController.popBackStack()
                })
        }

        composable<AddCategory> { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(CategoriesList)
            }
            val filterViewModel: CategoryListFilterViewModel = hiltViewModel(parentEntry)
            val viewModel: CategoriesListViewModel = hiltViewModel(parentEntry)

            AddCategoryScreen(
                filterViewModel = filterViewModel,
                onBackClick = { navController.popBackStack() },
                onActionPerformed = {
                    viewModel.presetFilters(null)
                    navController.popBackStack()
                }
            )

        }

        composable<UpdateCategory> { backStackEntry ->
            val params: UpdateCategory = backStackEntry.toRoute()
            val category = Json.decodeFromString(Category.serializer(), params.category)

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(CategoriesList)
            }
            val filterViewModel: CategoryListFilterViewModel = hiltViewModel(parentEntry)
            val viewModel: CategoriesListViewModel = hiltViewModel(parentEntry)

            AddCategoryScreen(
                filterViewModel = filterViewModel,
                onBackClick = { navController.popBackStack() },
                isUpdating = true,
                category = category,
                onActionPerformed = { viewModel.presetFilters(null) }
            )

        }

    }

}