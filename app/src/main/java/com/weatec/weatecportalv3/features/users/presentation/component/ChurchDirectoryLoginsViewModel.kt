package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.users.data.ChurchDirectoryLogin
import com.weatec.weatecportalv3.features.users.domain.use_case.DeleteChurchDirectoryLoginUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetChurchDirectoryLoginsUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class ChurchDirectoryLoginsViewModel @Inject constructor(
    private val getChurchDirectoryLoginsUseCase: GetChurchDirectoryLoginsUseCase,
    private val deleteChurchDirectoryLoginUseCase: DeleteChurchDirectoryLoginUseCase,
    private val userId: Int,
) : ViewModel() {

    private var _churchDirectoryState = MutableStateFlow(ChurchDirectoryState())
    val churchDirectoryState = _churchDirectoryState.asStateFlow()

    var showLoader =  mutableStateOf(false)

    init {
        if (PermissionsManager.canViewModule(Module.Users.ViewCdl)) {
            viewModelScope.launch {
                delay(100)
                getChurchDirectoryLoginsList()
            }
        }
    }

    private fun getChurchDirectoryLoginsList() {
        updateChurchDirectoryState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getChurchDirectoryLoginsUseCase.invoke(userId = userId, order = "desc", pagination = "false")
                .onSuccess { result ->
                    updateChurchDirectoryState(DataState.Success, result)
                }
                .onFailure {
                    updateChurchDirectoryState(DataState.Error(it.message ?: "Fetching user rules failed"), emptyList())
                }
        }
    }
    fun updateChurchDirectoryState(state: DataState = DataState.Idle, data: List<ChurchDirectoryLogin> = emptyList()) {
        _churchDirectoryState.update { it.copy(dataState = state, loginsList = data) }
    }

    fun deleteChurchDirectoryLogin(item: ChurchDirectoryLogin) {
        updateDeleteLoginState(DataState.Loading)
        viewModelScope.launch {
            deleteChurchDirectoryLoginUseCase.invoke(userId = item.id ?: 0)
                .onSuccess { result ->
                    removeLoginItem(item)
                    updateDeleteLoginState(DataState.SuccessWithMessage(result))
                }
                .onFailure {
                    updateDeleteLoginState(DataState.Error(it.message ?: "Fetching user rules failed"))
                }
        }
    }
    fun updateDeleteLoginState(state: DataState = DataState.Idle) {
        _churchDirectoryState.update { it.copy(deleteChurchDirectoryLoginState = state) }
    }
    private fun removeLoginItem(item: ChurchDirectoryLogin) {
        _churchDirectoryState.update { it.copy(loginsList = it.loginsList - item) }
    }

}


data class ChurchDirectoryState(
    val dataState: DataState = DataState.Idle,
    val loginsList: List<ChurchDirectoryLogin> = emptyList(),

    val deleteChurchDirectoryLoginState: DataState = DataState.Idle,
)