package com.weatec.weatecportalv3.features.congregation_groups.presentation.user_group_details

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupContact
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupDetailsUsersFilters
import com.weatec.weatecportalv3.features.congregation_groups.data.GroupUser
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupContact
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupContactsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupUser
import com.weatec.weatecportalv3.features.congregation_groups.data.api.UpdateGroupUsersRequest
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.DeleteGroupUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupContactsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupDetailsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupRulesUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupUsersUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupUsersWithDeviceCountUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupContactsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupDetailsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.UpdateGroupUsersUseCase
import com.weatec.weatecportalv3.features.congregation_groups.navigation.UserGroupDetails
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.dashboard.data.api.CommentData
import com.weatec.weatecportalv3.features.system_rules.data.Rule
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
import kotlin.collections.plus

@HiltViewModel
class UserGroupDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getGroupDetailsUseCase: GetGroupDetailsUseCase,
    private val updateGroupDetailsUseCase: UpdateGroupDetailsUseCase,
    private val deleteGroupUseCase: DeleteGroupUseCase,
    private val getGroupRulesUseCase: GetGroupRulesUseCase,
    private val getGroupContactsUseCase: GetGroupContactsUseCase,
    private val updateGroupContactsUseCase: UpdateGroupContactsUseCase,
    private val getGroupUsersWithDeviceCountUseCase: GetGroupUsersWithDeviceCountUseCase,
    private val getCongregationGroupsUseCase: GetCongregationGroupsUseCase,
    private val updateGroupUsersUseCase: UpdateGroupUsersUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase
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

    var showContactsSaveDialog = mutableStateOf(false)
    var showEmptyTypeDialog = mutableStateOf(false)
    var showUsersSaveDialog = mutableStateOf(false)
    val selectedContact = mutableStateOf<GroupContact?>(null)
    var validationError = mutableStateOf<String?>(null)
    val selectedCongregation = mutableStateOf<CongregationGroup?>(null)
    val selectedWMRCGroup = mutableStateOf<WmrcGroupData?>(null)
    val selectedUsers = mutableStateListOf<GroupUser>()

    val isHomeDeaconChecked = mutableStateOf<Boolean>(false)
    val isWeatecDeaconChecked = mutableStateOf<Boolean>(false)
    val isWMRCContactChecked = mutableStateOf<Boolean>(false)

    var userFilters = mutableStateOf<GroupDetailsUsersFilters>(GroupDetailsUsersFilters())
    val showUserFiltersDialog = mutableStateOf<Boolean>(false)

    val wmrcGroupsList: List<String>
        get() = _detailsState.value.groupContactsListBackup
            .filter { it.type?.contains("WMRC") == true && it.contactId != null }
            .map { it.type ?: "" }

    var tabIndex by mutableIntStateOf(0)
        private set

    fun onTabSelected(index: Int) {
        tabIndex = index
    }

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
                getGroupContacts()
                getGroups()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun filterUsers(filters: GroupDetailsUsersFilters) {
        userFilters.value = filters
        val users = _detailsState.value.groupUsersListBackup.applyFilters(filters)
        setGroupUsersState(DataState.Success, users)
    }

    fun onGroupSelection(user: GroupUser, group: String) {
        setGroupUsersState(
            DataState.Success,
            _detailsState.value.groupUsersList.map { item ->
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

    fun onUpdateUsersClick() {
        if (selectedWMRCGroup.value == null) {
            validateForm.value = true
            return
        }
        if (selectedUsers.isEmpty()) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Error("Please select at least one user to proceed"))
            }
            return
        }
        showUsersSaveDialog.value = true
    }

//    fun validateUsersListType() {
//        val usersWithEmptyType =
//            _detailsState.value.groupUsersList.filter { it.linkedGroups?.firstOrNull()?.groupContactWmrc?.selectedType == null }
//        if (usersWithEmptyType.isNotEmpty()) {
//            showEmptyTypeDialog.value = true
//        } else {
//            showUsersSaveDialog.value = true
//        }
//    }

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

//    fun getUsers() {
//        val userGroup = _userGroup.value
//        if (_detailsState.value.usersState == DataState.Idle && userGroup != null) {
//            viewModelScope.launch {
//                setUsersState(DataState.Loading, emptyList())
//                getGroupUsersUseCase.invoke(userGroup.groupId ?: 0).onSuccess {
//                    setUsersState(DataState.Success, it)
//                }.onFailure {
//                    setUsersState(
//                        DataState.Error(it.message ?: "Error Occurred"), emptyList()
//                    )
//                }
//            }
//        }
//    }
//
//    private suspend fun setUsersState(state: DataState, data: List<GroupUser>) {
//        dataStateMutex.withLock {
//            _detailsState.update {
//                it.copy(users = data, usersState = state)
//            }
//        }
//    }

    fun onCancelContactsClick() {
        setGroupContactsState(DataState.Success, _detailsState.value.groupContactsListBackup)
    }

    fun getGroupContacts() {
        validationError.value = null
        val group = _userGroup.value
        if (group != null) {
            viewModelScope.launch {
                setGroupContactsState(DataState.Loading, emptyList())
                getGroupContactsUseCase.invoke(
                    group.groupId ?: 0
                ).onSuccess {
                    var contacts = it
                    if (contacts.isEmpty()) {
                        contacts = listOf(
                            GroupContact(type = "Home Deacon", groupId = group.groupId),
                            GroupContact(type = "Weatec Deacon", groupId = group.groupId)
                        )
                    }
                    setGroupContactsListBackup(contacts)
                    setGroupContactsState(DataState.Success, contacts)
                    getGroupUsers()
                }.onFailure {
                    setGroupContactsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    fun setGroupContactsState(state: DataState, data: List<GroupContact>) {
        _detailsState.update {
            it.copy(
                groupContactsState = state,
                groupContactsList = data,
            )
        }
    }

    fun setGroupContactsListBackup(data: List<GroupContact>) {
//        val names = data.filter { it.type?.contains("WMRC") == true }.map { it.type ?: "" }
        _detailsState.update {
            it.copy(
                groupContactsListBackup = data, //wmrcGroupsList = names
            )
        }
    }

    fun onRemoveContact(contact: GroupContact) {
        var groupContactsList = _detailsState.value.groupContactsList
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

    fun onSelectNewContact(contact: Contact) {
        val selectedContact = selectedContact.value
        if (selectedContact != null) {
            setGroupContactsState(
                DataState.Success, _detailsState.value.groupContactsList.map { it ->
                    if (it == selectedContact) {
                        it.copy(contactId = contact.contactId, contact = contact)
                    } else {
                        it
                    }
                })
        } else {
            val wmrcCount =
                _detailsState.value.groupContactsList.filter { it.type?.contains("WMRC") == true }.size + 1
            setGroupContactsState(
                DataState.Success, _detailsState.value.groupContactsList + listOf(
                    GroupContact(
                        contactId = contact.contactId, type = "WMRC $wmrcCount", contact = contact
                    )
                )
            )
        }
    }

    fun onSaveContactsClick(updateAllUsersContacts: Boolean) {
        val emptyTypes = _detailsState.value.groupContactsList
            .filter { it.contact == null }
            .map { it.type }
        val alreadyUsedTypes = _detailsState.value.groupUsersList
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
        val group = _userGroup.value
        if (group != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateGroupContactsUseCase.invoke(
                    UpdateGroupContactsRequest(
                        groupId = group.groupId ?: 0,
                        contacts = _detailsState.value.groupContactsList.map {
                            UpdateGroupContact(
                                contactId = it.contactId, type = it.type
                            )
                        },
                        updateUserContact = updateAllUsersContacts
                    )
                ).onSuccess {
                    getGroupContacts()
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Contacts updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error"))
                }
            }
        }
    }

//    fun onCancelUsersClick() {
//        setGroupUsersState(DataState.Success, _detailsState.value.groupUsersListBackup)
//    }

    private fun getGroupUsers() {
        val group = _userGroup.value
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
        _detailsState.update {
            it.copy(
                groupUsersState = state,
                groupUsersList = data,
            )
        }
    }

    fun setGroupUsersListBackup(data: List<GroupUser>) {
        _detailsState.update {
            it.copy(groupUsersListBackup = data)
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
                selectedCongregation.value =
                    it.firstOrNull { it -> it.groupId == _userGroup.value?.groupId }
                getWmrcGroupsForSelectedCongregation()
            }.onFailure {
                setGroupsListState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    fun setGroupsListState(state: DataState, data: List<CongregationGroup>) {
        _detailsState.update {
            it.copy(groupsState = state, groupsList = data)
        }
    }

    fun onSaveUsersClick() {
        validationError.value = null
        val group = selectedCongregation.value
        if (group != null) {
            val contactTypes = listOfNotNull(
                if (isHomeDeaconChecked.value) "Home Deacon" else null,
                if (isWeatecDeaconChecked.value) "Weatec Deacon" else null,
                if (isWMRCContactChecked.value) "WMRC" else null
            ).joinToString(",")
            val userIds = selectedUsers.map { it.userId }.joinToString(",")
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateGroupUsersUseCase.invoke(
                    UpdateGroupUsersRequest(
                        contactTypes = contactTypes,
                        groupId = group.groupId,
                        type = selectedWMRCGroup.value?.type,
                        userId = userIds,
                    )
                ).onSuccess {
                    getGroupUsers()
                    getGroupContacts()
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Users updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error"))
                }
            }
        }
    }

    fun getWmrcGroupsForSelectedCongregation() {
        val group = selectedCongregation.value
        if (group?.groupId != null) {
            setWmrcGroupsState(DataState.Loading, emptyList())
            viewModelScope.launch {
                getWmrcGroupUseCase.invoke(group.groupId).onSuccess { data ->
                    setWmrcGroupsState(DataState.Success, data)
                }.onFailure {
                    setWmrcGroupsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    fun setWmrcGroupsState(state: DataState, data: List<WmrcGroupData>) {
        _detailsState.update {
            it.copy(wmrcGroupState = state, wmrcGroupsList = data)
        }
    }
}

data class GroupDetailsState(

    val contact: Contact? = null,

    val rulesState: DataState = DataState.Idle,
    val rules: List<Rule> = emptyList(),

//    val usersState: DataState = DataState.Idle,
//    val users: List<GroupUser> = emptyList(),

    val groupContactsState: DataState = DataState.Idle,
    val groupContactsList: List<GroupContact> = emptyList(),
    val groupContactsListBackup: List<GroupContact> = emptyList(),

    val groupUsersState: DataState = DataState.Idle,
    val groupUsersList: List<GroupUser> = emptyList(),
    val groupUsersListBackup: List<GroupUser> = emptyList(),

    val groupsState: DataState = DataState.Idle,
    val groupsList: List<CongregationGroup> = emptyList(),

    val wmrcGroupState: DataState = DataState.Loading,
    val wmrcGroupsList: List<WmrcGroupData> = emptyList(),

    )

fun List<GroupUser>.applyFilters(filters: GroupDetailsUsersFilters): List<GroupUser> {
    return this.filter { user ->
        val matchUserId = filters.userId?.let { filterValue ->
            user.userId?.toString()?.contains(filterValue, ignoreCase = true) == true
        } ?: true
        val matchName = filters.name?.let { filterValue ->
            user.name?.contains(filterValue, ignoreCase = true) == true
        } ?: true

        val matchEmail = filters.email?.let { filterValue ->
            user.email?.contains(filterValue, ignoreCase = true) == true
        } ?: true

        val matchCompany = filters.company?.let { filterValue ->
            user.companyName?.contains(filterValue, ignoreCase = true) == true
        } ?: true

        val matchPhone = filters.phone?.let { filterValue ->
            (user.phone?.contains(filterValue, ignoreCase = true) == true) ||
                    (user.cell?.contains(filterValue, ignoreCase = true) == true)
        } ?: true
        val matchWmrcGroup = filters.wmrcGroup?.let { groupName ->
            user.linkedGroups?.any {
                it.groupContactWmrc?.selectedType?.contains(
                    groupName,
                    ignoreCase = true
                ) == true
            } == true
        } ?: true

        matchUserId && matchName && matchEmail && matchCompany && matchPhone && matchWmrcGroup
    }
}