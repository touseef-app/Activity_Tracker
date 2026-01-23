package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.features.roles.data.Role
import com.weatec.weatecportalv3.features.users.domain.UserLoginInfo
import com.weatec.weatecportalv3.features.users.domain.use_case.CheckUsernameAvailabilityUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetRolesUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.find

class LoginInformationViewModel @Inject constructor(
    private val isUpdatingUser: Boolean = false,
    private val getRolesUseCase: GetRolesUseCase,
    private val checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase,
) : ViewModel() {

    init {
        viewModelScope.launch {
            delay(100)
            if (!isUpdatingUser){
                getRolesList()
            }
        }
    }
    val usernameError = mutableStateOf<String?>(null)
    val lastUsernameChecked = mutableStateOf<String?>(null)
    val validateForm = mutableStateOf(false)
    private val _focusField = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val focusField: SharedFlow<String> = _focusField

    fun requestFocus(key: String) {
        _focusField.tryEmit(key)
    }

    var loginInfo by mutableStateOf(UserLoginInfo())

    private var _userTypesListState = MutableStateFlow(UserTypesListState())
    val userTypesListState = _userTypesListState.asStateFlow()



    private fun getRolesList() {
        viewModelScope.launch {
            getRolesUseCase.invoke(false).onSuccess {
                setRolesState(DataState.Success, it)
                // Select "USER" as default if current user role is "WMRC"
                if (AppState.currentUser.value?.role == "WMRC"){
                    val role = it.find { role -> role.name == "USER" }
                    loginInfo = loginInfo.copy(userType = role)
                }
            }.onFailure {
                setRolesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    fun setRolesState(state: DataState, data: List<Role>) {
        _userTypesListState.update {
            it.copy(dataState = state, userTypesList = data)
        }
    }

    fun checkUsernameAvailability(username: String, userId: Int?) {
        if (lastUsernameChecked.value != username){
            lastUsernameChecked.value = username
            viewModelScope.launch {
                checkUsernameAvailabilityUseCase.invoke(
                    username, userId
                ).onSuccess {
                    usernameError.value = null
                }.onFailure {
                    if(it.message?.contains("Username is taken.") == true){
                        usernameError.value = it.message ?: ""
                    }
                }
            }
        }
    }

}
data class UserTypesListState(

    val dataState: DataState = DataState.Loading,
    val userTypesList: List<Role> = emptyList(),

    )