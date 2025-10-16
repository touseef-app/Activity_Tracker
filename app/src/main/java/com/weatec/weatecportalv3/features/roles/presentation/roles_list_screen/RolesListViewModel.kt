package com.weatec.weatecportalv3.features.roles.presentation.roles_list_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.features.roles.domain.usecase.GetRolesListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RolesListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    val getRolesListUseCase: GetRolesListUseCase,
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _roles = mutableStateOf<List<Role>>(emptyList())
    val roles: State<List<Role>> = _roles


    init {
        getRolesList()
    }

    fun getRolesList() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getRolesListUseCase.invoke().onSuccess { result ->
                _roles.value = result
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

}