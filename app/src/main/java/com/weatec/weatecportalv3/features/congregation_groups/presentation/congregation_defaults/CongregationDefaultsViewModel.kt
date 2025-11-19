package com.weatec.weatecportalv3.features.congregation_groups.presentation.congregation_defaults

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupContact
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupUser
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupContact
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupContactsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupUser
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupUsersRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupContactsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupUsersWithDeviceCountUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupContactsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupUsersUseCase
import com.weatec.weatecportalv3.features.contacts.data.Contact
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class CongregationDefaultsViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val getCongregationGroupsUseCase: GetCongregationGroupsUseCase,
    private val getGroupContactsUseCase: GetGroupContactsUseCase,
    private val updateGroupContactsUseCase: UpdateGroupContactsUseCase,
    private val getGroupUsersWithDeviceCountUseCase: GetGroupUsersWithDeviceCountUseCase,
    private val updateGroupUsersUseCase: UpdateGroupUsersUseCase
) : ViewModel() {

    val showLoader = mutableStateOf(false)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(CongregationDataState())
    val dataState = _dataState.asStateFlow()

    val selectedGroup = mutableStateOf<CongregationGroup?>(null)
    val selectedContact = mutableStateOf<GroupContact?>(null)

    var showAddDialog = mutableStateOf(false)
    var showContactsSaveDialog = mutableStateOf(false)
    var showEmptyTypeDialog = mutableStateOf(false)
    var showUsersSaveDialog = mutableStateOf(false)

    var validationError = mutableStateOf<String?>(null)

    val wmrcGroupsList: List<String>
        get() = _dataState.value.groupContactsListBackup
            .filter { it.type?.contains("WMRC") == true && it.contactId != null }
            .map { it.type ?: "" }

    init {
        getGroups()
    }

    fun validateUsersListType() {
        val usersWithEmptyType =
            _dataState.value.groupUsersList.filter { it.linkedGroups?.firstOrNull()?.groupContactWmrc?.selectedType == null }
        if (usersWithEmptyType.isNotEmpty()) {
            showEmptyTypeDialog.value = true
        } else {
            showUsersSaveDialog.value = true
        }
    }

    fun onSaveUsersClick(updateAllUsersContacts: Boolean) {
        validationError.value = null
        val group = selectedGroup.value
        if (group != null) {
            viewModelScope.launch {
//                _uiEvent.emit(DefaultUiEvent.Loading)
//                updateGroupUsersUseCase.invoke(
//                    UpdateGroupUsersRequest(
//                        users = _dataState.value.groupUsersList.map {
//                            UpdateGroupUser(
//                                type = it.linkedGroups?.firstOrNull()?.groupContactWmrc?.selectedType,
//                                userId = it.userId,
//                                groupId = group.groupId
//                            )
//                        },
//                        updateUserContact = updateAllUsersContacts
//                    )
//                ).onSuccess {
//                    getGroupUsers()
//                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Group users updated successfully"))
//                }.onFailure {
//                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error"))
//                }
            }
        }
    }

    fun onGroupSelection(user: GroupUser, group: String) {
        setGroupUsersState(
            DataState.Success,
            _dataState.value.groupUsersList.map { item ->
                if (item == user) {
                    item.copy(
                        linkedGroups = user.linkedGroups?.map {
                            it.copy(
                                groupContactWmrc = it.groupContactWmrc?.copy(
                                    selectedType = group
                                )
                            )
                        })
                } else {
                    item
                }
            }
        )
    }

    fun onSelectNewContact(contact: Contact) {
        val selectedContact = selectedContact.value
        if (selectedContact != null) {
            setGroupContactsState(
                DataState.Success, _dataState.value.groupContactsList.map { it ->
                    if (it == selectedContact) {
                        it.copy(contactId = contact.contactId, contact = contact)
                    } else {
                        it
                    }
                })
        } else {
            val wmrcCount =
                _dataState.value.groupContactsList.filter { it.type?.contains("WMRC") == true }.size + 1
            setGroupContactsState(
                DataState.Success, _dataState.value.groupContactsList + listOf(
                    GroupContact(
                        contactId = contact.contactId, type = "WMRC $wmrcCount", contact = contact
                    )
                )
            )
        }
    }

    fun onRemoveContact(contact: GroupContact) {
        var groupContactsList = _dataState.value.groupContactsList
            .map {
                if (it == contact) {
                    it.copy(contact = null, contactId = null)
                } else {
                    it
                }
            }
//        val notWMRC =
//            groupContactsList.filter { it.type?.contains("WMRC") == false }
//        val wmrc = groupContactsList
//            .filter { it.type?.contains("WMRC") == true }
//            .mapIndexed { index, item ->
//                if (item.type?.contains("WMRC") == true) {
//                    item.copy(
//                        type = "WMRC ${index + 1}"
//                    )
//                } else {
//                    item
//                }
//            }
//        groupContactsList = notWMRC + wmrc
        setGroupContactsState(
            DataState.Success, groupContactsList
        )
    }

    fun onCancelContactsClick() {
        setGroupContactsState(DataState.Success, _dataState.value.groupContactsListBackup)
    }

    fun onCancelUsersClick() {
        setGroupUsersState(DataState.Success, _dataState.value.groupUsersListBackup)
    }

    fun onSaveContactsClick(updateAllUsersContacts: Boolean) {
        val emptyTypes = _dataState.value.groupContactsList
            .filter { it.contact == null }
            .map { it.type }
        val alreadyUsedTypes = _dataState.value.groupUsersListBackup
            .flatMap { it ->
                it.linkedGroups?.map { it.groupContactWmrc?.selectedType } ?: emptyList()
            }
            .distinct()
        val removedUsedTypes = alreadyUsedTypes.intersect(emptyTypes)
        if (removedUsedTypes.isNotEmpty()) {
            val joined = removedUsedTypes.joinToString(", ")
            validationError.value =
                "Please assign contact to $joined type group contact or remove $joined from user's WMRC group."
            return
        } else {
            validationError.value = null
        }
        val group = selectedGroup.value
        if (group != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateGroupContactsUseCase.invoke(
                    UpdateGroupContactsRequest(
                        groupId = group.groupId ?: 0,
                        contacts = _dataState.value.groupContactsList.map {
                            UpdateGroupContact(
                                contactId = it.contactId, type = it.type
                            )
                        },
                        updateUserContact = updateAllUsersContacts
                    )
                ).onSuccess {
                    getGroupContacts()
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Group contacts updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error"))
                }
            }
        }
    }

    fun getGroups() {
        if (!PermissionsManager.canViewModule(Module.CongregationDefaults.View)) {
            return
        }
        viewModelScope.launch {
            setGroupsListState(DataState.Loading, emptyList())
            getCongregationGroupsUseCase.invoke(
                GetCongregationGroupsRequest(
                    pagination = "false",
                    activeYN = null,
                    refGroupTypeCd = null,
                    order = "asc",
                    sort = "name_tx"
                )
            ).onSuccess {
                setGroupsListState(DataState.Success, it)
            }.onFailure {
                setGroupsListState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    fun setGroupsListState(state: DataState, data: List<CongregationGroup>) {
        _dataState.update {
            it.copy(groupsState = state, groupsList = data)
        }
    }

    fun getGroupContacts() {
        validationError.value = null
        val group = selectedGroup.value
        if (group != null) {
            viewModelScope.launch {
                setGroupContactsState(DataState.Loading, emptyList())
                getGroupContactsUseCase.invoke(
                    group.groupId ?: 0
                ).onSuccess {
                    setGroupContactsListBackup(it)
                    setGroupContactsState(DataState.Success, it)
                    getGroupUsers()
                }.onFailure {
                    setGroupContactsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    fun setGroupContactsState(state: DataState, data: List<GroupContact>) {
        _dataState.update {
            it.copy(
                groupContactsState = state,
                groupContactsList = data,
            )
        }
    }

    fun setGroupContactsListBackup(data: List<GroupContact>) {
//        val names = data.filter { it.type?.contains("WMRC") == true }.map { it.type ?: "" }
        _dataState.update {
            it.copy(
                groupContactsListBackup = data, //wmrcGroupsList = names
            )
        }
    }

    private fun getGroupUsers() {
        val group = selectedGroup.value
        if (group != null) {
            viewModelScope.launch {
                setGroupUsersState(DataState.Loading, emptyList())
                getGroupUsersWithDeviceCountUseCase.invoke(
                    group.groupId ?: 0
                ).onSuccess {
                    val groups = wmrcGroupsList
                    val arr = it.map { user ->
                        if (groups.contains(user.linkedGroups?.firstOrNull()?.groupContactWmrc?.selectedType)) {
                            user
                        } else {
                            user.copy(
                                linkedGroups = user.linkedGroups?.map {
                                    it.copy(
                                        groupContactWmrc = it.groupContactWmrc?.copy(
                                            selectedType = null
                                        )
                                    )
                                })
                        }
                    }
                    setGroupUsersListBackup(arr)
                    setGroupUsersState(DataState.Success, arr)
                }.onFailure {
                    setGroupUsersState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    fun setGroupUsersState(state: DataState, data: List<GroupUser>) {
        _dataState.update {
            it.copy(
                groupUsersState = state,
                groupUsersList = data,
            )
        }
    }

    fun setGroupUsersListBackup(data: List<GroupUser>) {
        _dataState.update {
            it.copy(groupUsersListBackup = data)
        }
    }
}


data class CongregationDataState(

    val groupsState: DataState = DataState.Idle,
    val groupsList: List<CongregationGroup> = emptyList(),

    val groupContactsState: DataState = DataState.Idle,
    val groupContactsList: List<GroupContact> = emptyList(),
    val groupContactsListBackup: List<GroupContact> = emptyList(),
//    val wmrcGroupsList: List<String> = emptyList(),

    val groupUsersState: DataState = DataState.Idle,
    val groupUsersList: List<GroupUser> = emptyList(),
    val groupUsersListBackup: List<GroupUser> = emptyList(),

    )