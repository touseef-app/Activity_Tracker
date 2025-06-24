package com.example.weatec.features.apps.presentation.edit_app_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.data.api.GetAppGuidelineCategoriesRequest
import com.example.weatec.features.apps.data.api.GetInstallerSourcesRequest
import com.example.weatec.features.apps.domain.usecase.GetAllAppGroupsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAllAppGuidelineCategoriesUseCase
import com.example.weatec.features.apps.domain.usecase.GetCategoryLevelsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppGuidelineCategoriesUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppTypesUseCase
import com.example.weatec.features.apps.domain.usecase.GetInstallerSourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommonDataViewModel @Inject constructor(
    val getAppGroupsUseCase: GetAllAppGroupsUseCase,
    val getInstallerSourcesUseCase: GetInstallerSourcesUseCase,
    val getAppGuidelineCategoriesUseCase: GetAllAppGuidelineCategoriesUseCase,
    val getCategoryLevelsUseCase: GetCategoryLevelsUseCase,
    val getAppTypesUseCase: GetAppTypesUseCase
) : ViewModel() {

    private var _dataState = MutableStateFlow(CommonDataState())
    val dataState = _dataState.asStateFlow()

    init {
        getAppTypes()
        getAppGroupsList()
        getInstallerSourcesList()
        getAppGuidelineCategories()
        getCategoryLevels()
    }

    fun getAppTypes() {
        viewModelScope.launch {
            getAppTypesUseCase.invoke().onSuccess { result ->
                setAppTypesState(DataState.Success, result)
            }.onFailure { error ->
                setAppTypesState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setAppTypesState(state: DataState, data: List<AppType>) {
        _dataState.update {
            it.copy(appTypesState = state, appTypesList = data)
        }
    }

    fun getAppGroupsList() {
        viewModelScope.launch {
            getAppGroupsUseCase.invoke().onSuccess { result ->
                setAppGroupsState(DataState.Success, result)
            }.onFailure { error ->
                setAppGroupsState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setAppGroupsState(state: DataState, data: List<AppGroup>) {
        _dataState.update {
            it.copy(appGroupsState = state, appGroupsList = data)
        }
    }

    private fun getInstallerSourcesList() {
        viewModelScope.launch {
            getInstallerSourcesUseCase.invoke(
                GetInstallerSourcesRequest(page = 1)
            ).onSuccess { result ->
                setInstallerSourcesState(DataState.Success, result.data ?: emptyList())
            }.onFailure { error ->
                setInstallerSourcesState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setInstallerSourcesState(state: DataState, data: List<InstallerSource>) {
        _dataState.update {
            it.copy(installerSourcesListState = state, installerSourcesList = data)
        }
    }

    private fun getCategoryLevels() {
        viewModelScope.launch {
            getCategoryLevelsUseCase.invoke().onSuccess { result ->
                setCategoryLevelsState(DataState.Success, result)
            }.onFailure { error ->
                setCategoryLevelsState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setCategoryLevelsState(state: DataState, data: List<AppCategoryLevel>) {
        _dataState.update {
            it.copy(categoryLevelsState = state, categoryLevelsList = data)
        }
    }

    private fun getAppGuidelineCategories() {
        viewModelScope.launch {
            getAppGuidelineCategoriesUseCase.invoke().onSuccess { result ->
                val groupedByCategory = result.groupBy { it.categoryType ?: "" }
                setAppGuidelineCategoriesState(DataState.Success, groupedByCategory)
            }.onFailure { error ->
                setAppGuidelineCategoriesState(DataState.Error(error.message ?: ""), emptyMap())
            }
        }
    }

    private fun setAppGuidelineCategoriesState(
        state: DataState,
        data: Map<String, List<AppGuidelineCategory>>
    ) {
        _dataState.update {
            it.copy(guidelinesCategoriesState = state, guidelinesCategoriesList = data)
        }
    }

}

data class CommonDataState(

    val appTypesState: DataState = DataState.Loading,
    val appTypesList: List<AppType> = emptyList(),

    val appGroupsState: DataState = DataState.Loading,
    val appGroupsList: List<AppGroup> = emptyList(),

    val guidelinesCategoriesState: DataState = DataState.Loading,
    val guidelinesCategoriesList: Map<String, List<AppGuidelineCategory>> = emptyMap(),

    val categoryLevelsState: DataState = DataState.Loading,
    val categoryLevelsList: List<AppCategoryLevel> = emptyList(),

    val installerSourcesListState: DataState = DataState.Loading,
    val installerSourcesList: List<InstallerSource> = emptyList()

)