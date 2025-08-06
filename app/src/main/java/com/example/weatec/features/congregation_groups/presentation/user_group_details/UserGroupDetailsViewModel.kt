package com.example.weatec.features.congregation_groups.presentation.user_group_details

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.congregation_groups.data.CongregationGroup
import com.example.weatec.features.congregation_groups.data.GroupUser
import com.example.weatec.features.congregation_groups.domain.use_case.DeleteGroupUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetGroupDetailsUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetGroupRulesUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetGroupUsersUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetGroupUsersWithDeviceCountUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.UpdateGroupDetailsUseCase
import com.example.weatec.features.congregation_groups.navigation.UserGroupDetails
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.system_rules.data.Rule
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class UserGroupDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getGroupDetailsUseCase: GetGroupDetailsUseCase,
    private val updateGroupDetailsUseCase: UpdateGroupDetailsUseCase,
    private val deleteGroupUseCase: DeleteGroupUseCase,
    private val getGroupRulesUseCase: GetGroupRulesUseCase,
    private val getGroupUsersUseCase: GetGroupUsersUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var name = mutableStateOf<String?>(null)

    private var _userGroup = mutableStateOf<CongregationGroup?>(null)
    val userGroup = _userGroup

    private var _detailsState = MutableStateFlow(GroupDetailsState())
    val detailsState = _detailsState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        val id = savedStateHandle.toRoute<UserGroupDetails>().groupId
        if (id != null) {
            getDetails(id)
        }
    }

    private fun populate() {
        val userGroup = _userGroup.value
        if (userGroup != null) {
            name.value = userGroup.name ?: ""
        }
    }

    private fun getDetails(type: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getGroupDetailsUseCase.invoke(type).onSuccess {
                _userGroup.value = it
                populate()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave() {
        if (
            (name.value == null || name.value?.isEmpty() == true)
        ) {
            return
        }
        val userGroup = _userGroup.value
        if (userGroup != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateGroupDetailsUseCase.invoke(
                    userGroup.copy(name = name.value)
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Group updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

    fun deleteGroup() {
        val userGroup = _userGroup.value
        if (userGroup != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                deleteGroupUseCase.invoke(
                    userGroup
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.RecordDeleted("Group deleted successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

    fun getRules() {
        val userGroup = _userGroup.value
        if (_detailsState.value.rulesState == DataState.Idle && userGroup != null) {
            viewModelScope.launch {
                setRulesState(DataState.Loading, emptyList())
                getGroupRulesUseCase.invoke(userGroup.groupId ?: 0).onSuccess {
                    setRulesState(DataState.Success, it)
                }.onFailure {
                    setRulesState(
                        DataState.Error(it.message ?: "Error Occurred"), emptyList()
                    )
                }
            }
        }
    }

    private suspend fun setRulesState(state: DataState, data: List<Rule>) {
        dataStateMutex.withLock {
            _detailsState.update {
                it.copy(rules = data, rulesState = state)
            }
        }
    }

    fun getUsers() {
        val userGroup = _userGroup.value
        if (_detailsState.value.usersState == DataState.Idle && userGroup != null) {
            viewModelScope.launch {
                setUsersState(DataState.Loading, emptyList())
                getGroupUsersUseCase.invoke(userGroup.groupId ?: 0).onSuccess {
                    setUsersState(DataState.Success, it)
                }.onFailure {
                    setUsersState(
                        DataState.Error(it.message ?: "Error Occurred"), emptyList()
                    )
                }
            }
        }
    }

    private suspend fun setUsersState(state: DataState, data: List<GroupUser>) {
        dataStateMutex.withLock {
            _detailsState.update {
                it.copy(users = data, usersState = state)
            }
        }
    }
}

data class GroupDetailsState(

    val contact: Contact? = null,

    val rulesState: DataState = DataState.Idle,
    val rules: List<Rule> = emptyList(),

    val usersState: DataState = DataState.Idle,
    val users: List<GroupUser> = emptyList()

)