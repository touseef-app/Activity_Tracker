package com.example.weatec.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.roles.data.PermissionGroup
import com.example.weatec.features.roles.domain.usecase.GetPermissionGroupsUseCase
import com.example.weatec.features.settings.domain.usecase.GetModulesUseCase
import com.example.weatec.features.settings.domain.usecase.GetTypesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject


@HiltViewModel
class CommonDataViewModel @Inject constructor(
    private val getModulesUseCase: GetModulesUseCase,
    private val getTypesUseCase: GetTypesUseCase,
) : ViewModel() {

    private val dataStateMutex = Mutex()
    private var _dataState = MutableStateFlow(CommonDataState())
    val dataState = _dataState.asStateFlow()

    init {
        getTypes()
        getModules()
    }

    private fun getTypes() {
        viewModelScope.launch {
            setTypesState(DataState.Loading, emptyList())
            getTypesUseCase.invoke().onSuccess {
                setTypesState(DataState.Success, it)
            }.onFailure {
                setTypesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setTypesState(state: DataState, data: List<String>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(typesState = state, typesList = data)
            }
        }
    }

    private fun getModules() {
        viewModelScope.launch {
            setModulesState(DataState.Loading, emptyList())
            getModulesUseCase.invoke().onSuccess {
                setModulesState(DataState.Success, it)
            }.onFailure {
                setModulesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setModulesState(state: DataState, data: List<String>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(modulesState = state, modulesList = data)
            }
        }
    }

}

data class CommonDataState(

    val modulesState: DataState = DataState.Loading,
    val modulesList: List<String> = emptyList(),

    val typesState: DataState = DataState.Loading,
    val typesList: List<String> = emptyList()

    )