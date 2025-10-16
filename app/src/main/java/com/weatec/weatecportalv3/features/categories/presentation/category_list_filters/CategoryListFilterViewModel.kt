package com.weatec.weatecportalv3.features.categories.presentation.category_list_filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.categories.data.CategoryType
import com.weatec.weatecportalv3.features.categories.domain.use_case.GetCategoryTypesUseCase
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetCategoryLevelsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class CategoryListFilterViewModel @Inject constructor(
    private val getCategoryLevelsUseCase: GetCategoryLevelsUseCase,
    private val getCategoryTypesUseCase: GetCategoryTypesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(CategoriesFilterState())
    val filtersState = _filtersState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        getLevelsList()
        getCategoryTypesList()
    }

    private fun getLevelsList() {
        viewModelScope.launch {
            setLevelsState(DataState.Success, emptyList())
            getCategoryLevelsUseCase.invoke().onSuccess {
                setLevelsState(DataState.Success, it)
            }.onFailure {
                setLevelsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setLevelsState(state: DataState, data: List<RefCategoryLevel>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(levelsState = state, levelsList = data )
            }
        }
    }

    private fun getCategoryTypesList() {
        viewModelScope.launch {
            setTypesState(DataState.Success, emptyList())
            getCategoryTypesUseCase.invoke().onSuccess {
                setTypesState(DataState.Success, it)
            }.onFailure {
                setTypesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setTypesState(state: DataState, data: List<CategoryType>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(typesState = state, typesList = data )
            }
        }
    }


}

data class CategoriesFilterState(

    val levelsState: DataState = DataState.Loading,
    val levelsList: List<RefCategoryLevel> = emptyList(),

    val typesState: DataState = DataState.Loading,
    val typesList: List<CategoryType> = emptyList(),

    )