package com.example.weatec.features.settings.presentation.ref_category_levels.ref_category_levels_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.settings.data.RefCategoryLevel
import com.example.weatec.features.settings.domain.usecase.GetCategoryLevelsUseCase
import com.example.weatec.features.settings.data.SettingsListFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class RefCategoryLevelsListViewModel @Inject constructor(
    private val getCategoryLevelsUseCase: GetCategoryLevelsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _selectedFilters = mutableStateOf(SettingsListFilter())
    val selectedFilters = _selectedFilters

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _listData = mutableStateOf<List<RefCategoryLevel>>(emptyList())
    val listData: State<List<RefCategoryLevel>> = _listData

    init {
        getList(currentPage)
    }

    fun updateFilters(newFilters: SettingsListFilter) {
        _selectedFilters.value = newFilters
        _listData.value = emptyList()
        resetList()
    }

    fun presetFilters() {
        var filters = SettingsListFilter()
        updateFilters(filters)
    }


    fun loadNextPage() {
        if (currentPage < totalPages) {
            getList(currentPage + 1)
        }
    }

    fun resetList() {
        currentPage = 1
        totalPages = 1
        getList(currentPage)
    }

    fun getList(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getCategoryLevelsUseCase.invoke().onSuccess { result ->
                _listData.value += result//.data ?: emptyList()
//                currentPage = result.currentPage
//                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}