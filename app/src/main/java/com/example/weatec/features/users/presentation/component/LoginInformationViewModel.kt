package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.Role
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class LoginInformationViewModel @Inject constructor(
    private val getRolesUseCase: GetRolesUseCase,
) : ViewModel() {

    init {
        viewModelScope.launch {
            delay(100)
            getRolesList()
        }
    }

    var loginInfo by mutableStateOf(UserLoginInfo())

    private var _userTypesListState = MutableStateFlow(UserTypesListState())
    val userTypesListState = _userTypesListState.asStateFlow()


    fun requiredFieldValidation(value : String): String?{
        return if (value.isEmpty()) {
            "Field is required"
        } else {
            null
        }
    }

    fun confirmPasswordValidation(value : String, password: String): String?{
        return if (value != password) {
            "Password and ConfirmPassword not matching"
        } else {
            null
        }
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
        _userTypesListState.update {
            it.copy(dataState = state, userTypesList = data)
        }
    }

}
data class UserTypesListState(

    val dataState: DataState = DataState.Loading,
    val userTypesList: List<Role> = emptyList(),

    )

data class UserLoginInfo(
    val userName: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val userType: Role = Role(),
    val loginMonthLoginHistory: String = "",
)