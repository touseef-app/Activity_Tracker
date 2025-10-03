package com.example.weatec.features.apps.presentation.app_categories.app_categories_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.apps.data.AppCategoriesFilters
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.example.weatec.features.apps.domain.usecase.DeleteAppGuidelineCategoryUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppGuidelineCategoriesUseCase
import com.example.weatec.features.apps.domain.usecase.UpdateAppGuidelineCategoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppCategoriesListViewModel @Inject constructor(
    val getAppGuidelineCategoriesUseCase: GetAppGuidelineCategoriesUseCase,
    private val deleteAppGuidelineCategoryUseCase: DeleteAppGuidelineCategoryUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _categories = mutableStateOf<List<AppGuidelineCategory>>(emptyList())
    val categories: State<List<AppGuidelineCategory>> = _categories

    private var _selectedFilters = mutableStateOf(AppCategoriesFilters())
    val selectedFilters = _selectedFilters

    init {
        getGroupsList(currentPage)
    }

    fun updateFilters(newFilters: AppCategoriesFilters) {
        _selectedFilters.value = newFilters
        _categories.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = AppCategoriesFilters()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
            getGroupsList(currentPage + 1)
        }
    }

    private fun resetList() {
        currentPage = 1
        totalPages = 1
        getGroupsList(currentPage)
    }

    private fun getGroupsList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppGuidelineCategoriesUseCase.invoke(
                GetAppGuidelineCategoriesRequest(
                    name = _selectedFilters.value.categoryName?.let { "like:$it" },
                    id = _selectedFilters.value.categoryID?.toIntOrNull(),
                    level = _selectedFilters.value.categoryLevel?.categoryLevelCD,
                    type = _selectedFilters.value.categoryType,
                    page = page,
                )
            ).onSuccess { result ->
                _categories.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun deleteAppCategory(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteAppGuidelineCategoryUseCase.invoke(
                id
            ).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}