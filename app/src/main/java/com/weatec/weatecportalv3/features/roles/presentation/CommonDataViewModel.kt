package com.weatec.weatecportalv3.features.roles.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.roles.data.PermissionGroup
import com.weatec.weatecportalv3.features.roles.domain.usecase.GetPermissionGroupsUseCase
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
    val getPermissionGroupsUseCase: GetPermissionGroupsUseCase,
) : ViewModel() {

    private val dataStateMutex = Mutex()
    private var _dataState = MutableStateFlow(CommonDataState())
    val dataState = _dataState.asStateFlow()

    init {
        getPermissionGroups()
    }

    fun getPermissionGroups() {
        viewModelScope.launch {
            getPermissionGroupsUseCase.invoke().onSuccess { result ->
                setPermissionGroupsState(DataState.Success, result)
            }.onFailure { error ->
                setPermissionGroupsState(
                    DataState.Error(error.message ?: ""),
                    emptyList()
                )
            }
        }
    }

    private suspend fun setPermissionGroupsState(state: DataState, data: List<PermissionGroup>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(permissionGroupsState = state, permissionGroupsList = data)
            }
        }
    }

}

data class CommonDataState(

    val permissionGroupsState: DataState = DataState.Loading,
    val permissionGroupsList: List<PermissionGroup> = emptyList(),

    )