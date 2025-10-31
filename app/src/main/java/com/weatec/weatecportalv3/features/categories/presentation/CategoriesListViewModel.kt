package com.weatec.weatecportalv3.features.categories.presentation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.categories.data.CategoriesListFilters
import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.features.categories.data.api.GetCategoriesRequest
import com.weatec.weatecportalv3.features.categories.domain.use_case.DeleteCategoryUseCase
import com.weatec.weatecportalv3.features.categories.domain.use_case.GetCategoryListUseCase
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesListViewModel @Inject constructor(
    private val getCategoryListUseCase: GetCategoryListUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(false)
    val score = mutableStateOf("")
    val comment = mutableStateOf("")
    val status = mutableStateOf<IncidentStatus?>(null)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _deleteUiEvent = MutableSharedFlow<DefaultUiEvent>()
    val deleteUiEvent = _deleteUiEvent.asSharedFlow()

    private val _selectedFilters = mutableStateOf<CategoriesListFilters?>(null)
    val selectedFilters = _selectedFilters

    private var _categories = mutableStateOf<List<Category>>(emptyList())
    val categories: MutableState<List<Category>> = _categories

    var currentPage: Int = 1
    var totalPages: Int = 1

    init {
        presetFilters(null)
    }

    fun updateFilters(newFilters: CategoriesListFilters) {
        _selectedFilters.value = newFilters
        _categories.value = emptyList()
        resetList()
    }

    fun loadNextPage() {
        if (currentPage < totalPages && !showLoader.value) {
            currentPage += 1
            getCategories(currentPage)
        }
    }

    fun presetFilters(filters: CategoriesListFilters?) {
        if (filters != null){
            updateFilters(filters)
        }else{
            updateFilters(CategoriesListFilters())
        }
    }

    private fun resetList() {
        currentPage = 1
        totalPages = 1
        getCategories(currentPage)
    }

    private fun getCategories(page: Int) {
        viewModelScope.launch {
            showLoader.value = true
            _uiEvent.emit(DefaultUiEvent.Loading)
            getCategoryListUseCase.invoke(
                GetCategoriesRequest(
                    page = page,
                    sourceCategoryId = _selectedFilters.value?.sourceId,
                    name = if (_selectedFilters.value?.name != null) "like:" + _selectedFilters.value?.name else null,
                    categoryType = _selectedFilters.value?.type?.categoryTypeCd,
                    level = _selectedFilters.value?.level?.categoryLevelCD,
                    topLevelName = _selectedFilters.value?.topLevelName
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

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            showLoader.value = true
            _deleteUiEvent.emit(DefaultUiEvent.Loading)
            deleteCategoryUseCase.invoke(
                category.categoryId ?: -1
            ).onSuccess { result ->
                _categories.value = _categories.value - category
                _deleteUiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
            }.onFailure { error ->
                _deleteUiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}