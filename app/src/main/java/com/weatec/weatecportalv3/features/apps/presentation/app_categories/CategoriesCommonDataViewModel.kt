package com.weatec.weatecportalv3.features.apps.presentation.app_categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetCategoryLevelsUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetCategoryTypesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesCommonDataViewModel @Inject constructor(
    private val getCategoryLevelsUseCase: GetCategoryLevelsUseCase,
    private val getCategoryTypesUseCase: GetCategoryTypesUseCase
) : ViewModel() {

    private var _filtersState = MutableStateFlow(CategoriesDataState())
    val filtersState = _filtersState.asStateFlow()

    init {
        getLevelsList()
        getTypesList()
    }

    private fun getTypesList() {
        viewModelScope.launch {
            getCategoryTypesUseCase.invoke().onSuccess {
                setTypesState(DataState.Success, it)
            }.onFailure {
                setTypesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun getLevelsList() {
        viewModelScope.launch {
            getCategoryLevelsUseCase.invoke().onSuccess {
                setLevelsState(DataState.Success, it)
            }.onFailure {
                setLevelsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setTypesState(state: DataState, data: List<String>) {
        _filtersState.update {
            it.copy(typesState = state, typesList = data)
        }
    }

    private fun setLevelsState(state: DataState, data: List<RefCategoryLevel>) {
        _filtersState.update {
            it.copy(levelsState = state, levelsList = data)
        }
    }

}

data class CategoriesDataState(

    val typesState: DataState = DataState.Loading,
    val typesList: List<String> = emptyList(),

    val levelsState: DataState = DataState.Loading,
    val levelsList: List<RefCategoryLevel> = emptyList()
)