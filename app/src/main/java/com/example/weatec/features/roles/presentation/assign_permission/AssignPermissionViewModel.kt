package com.example.weatec.features.roles.presentation.assign_permission

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.roles.data.PermissionGroup
import com.example.weatec.features.roles.data.api.UpdatePermissionRequest
import com.example.weatec.features.roles.domain.usecase.GetPermissionGroupsForRoleUseCase
import com.example.weatec.features.roles.domain.usecase.UpdatePermissionsUseCase
import com.example.weatec.features.roles.navigation.AssignPermissions
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AssignPermissionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    val getPermissionGroupsForRoleUseCase: GetPermissionGroupsForRoleUseCase,
    val updatePermissionsUseCase: UpdatePermissionsUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _permissions = mutableStateOf<List<PermissionGroup>>(emptyList())
    val permissions: State<List<PermissionGroup>> = _permissions

    private val roleId:Int = savedStateHandle.toRoute<AssignPermissions>().roleId

    init {
        getPermissions(roleId)
    }

    fun getPermissions(roleId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getPermissionGroupsForRoleUseCase.invoke(roleId).onSuccess { result ->
                _permissions.value = result
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun updatePermission(newPermission: PermissionGroup) {
        val permissions = _permissions.value.toMutableList()
        val index = permissions.indexOfFirst { it.name == newPermission.name }
        if (index != -1) {
            permissions[index] = newPermission
        } else {
            permissions.add(newPermission)
        }
        _permissions.value = permissions
    }

    fun onSave() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updatePermissionsUseCase.invoke(UpdatePermissionRequest(
                roleId = roleId,
                permissions = _permissions.value.associate { it.name!! to it.capabilities!! }
            )).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Permissions updated successfully"))

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}