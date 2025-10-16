package com.weatec.weatecportalv3.features.users.presentation.users_filter_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.features.users.domain.use_case.GetRolesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsersFilterViewModel @Inject constructor(
    private val getRolesUseCase: GetRolesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(UsersFilterState())
    val filtersState = _filtersState.asStateFlow()

    init {
        getRolesList()
    }


    private fun getRolesList() {
        viewModelScope.launch {
            getRolesUseCase.invoke(false).onSuccess {
                setRolesState(DataState.Success, it)
            }.onFailure {
                setRolesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setRolesState(state: DataState, data: List<Role>) {
        _filtersState.update {
            it.copy(rolesState = state, rolesList = data)
        }
    }

}

data class UsersFilterState(

    val rolesState: DataState = DataState.Loading,
    val rolesList: List<Role> = emptyList(),
)