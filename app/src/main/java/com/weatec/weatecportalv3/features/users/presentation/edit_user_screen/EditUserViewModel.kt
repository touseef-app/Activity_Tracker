package com.weatec.weatecportalv3.features.users.presentation.edit_user_screen

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.features.users.data.UserType
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.formatPhoneNumber
import com.weatec.weatecportalv3.core.utils.unformatPhoneNumber
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetUserAssignedAppsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.users.data.api.UpdateUserRequest
import com.weatec.weatecportalv3.features.users.domain.use_case.DeleteChurchDirectoryLoginUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.DeleteUserUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetAllStatesUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetChurchDirectoryLoginsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetDivisionAccessUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupsWmrcUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetTempDivisionAccessUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetLoginHistoryUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetRolesUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetTempDivisionUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserContactsUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserDetailUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetUserRulesUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.GetWmrcCongregationsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import com.weatec.weatecportalv3.features.users.data.api.EmailNewPasswordRequest
import com.weatec.weatecportalv3.features.users.domain.UserLoginInfo
import com.weatec.weatecportalv3.features.users.domain.UserPersonalInfo
import com.weatec.weatecportalv3.features.users.domain.ValidationResult
import com.weatec.weatecportalv3.features.users.domain.use_case.CheckUsernameAvailabilityUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.EmailNewPasswordUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.RelocateUserUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.RemoveUserContactUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.UpdateUserContactUseCase
import com.weatec.weatecportalv3.features.users.domain.use_case.UpdateUserUseCase
import com.weatec.weatecportalv3.features.users.navigation.EditUser
import com.weatec.weatecportalv3.features.users.presentation.component.ChurchDirectoryLoginsViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.LoginInformationViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.OtherInformationViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.PersonalInformationViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.RulesSpecificToUserViewModel
import com.weatec.weatecportalv3.features.users.presentation.component.UserAssignedAppsViewModel
import com.weatec.weatecportalv3.features.users.presentation.user_contacts_screen.UserContactsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditUserViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRolesUseCase: GetRolesUseCase,
    private val getCongregationGroupsUseCase: GetCongregationGroupsUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
    private val getGroupsWmrcUseCase: GetGroupsWmrcUseCase,
    private val getDivisionAccessUseCase: GetDivisionAccessUseCase,
    private val getTempDivisionAccessUseCase: GetTempDivisionAccessUseCase,
    private val getAllStatesUseCase: GetAllStatesUseCase,
    private val getUserAssignedAppsUseCase: GetUserAssignedAppsUseCase,
    private val getChurchDirectoryLoginsUseCase: GetChurchDirectoryLoginsUseCase,
    private val deleteChurchDirectoryLoginUseCase: DeleteChurchDirectoryLoginUseCase,
    private val getUserRulesUseCase: GetUserRulesUseCase,
    private val getUserContactsUseCase: GetUserContactsUseCase,
    private val updateUserContactUseCase: UpdateUserContactUseCase,
    private val removeUserContactUseCase: RemoveUserContactUseCase,
    private val updateContactUseCase: UpdateContactDetailsUseCase,
    private val getLoginHistoryUseCase: GetLoginHistoryUseCase,
    private val getUserDetailUseCase: GetUserDetailUseCase,
    private val getTempDivisionUseCase: GetTempDivisionUseCase,
    private val getWmrcCongregationsUseCase: GetWmrcCongregationsUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
    private val relocateUserUseCase: RelocateUserUseCase,
    private val emailNewPasswordUseCase: EmailNewPasswordUseCase,
    private val checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase,
) : ViewModel() {

    val userId: Int = checkNotNull(savedStateHandle.toRoute<EditUser>().userId)
    val oldUsername = mutableStateOf<String?>(null)
    val showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _relocateUiEvent = MutableSharedFlow<DefaultUiEvent>()
    val relocateUiEvent = _relocateUiEvent.asSharedFlow()

//    val userId: Int = checkNotNull(savedStateHandle["userId"])

    private val _userToEdit = MutableStateFlow(User())
    val userToEdit: StateFlow<User> = _userToEdit

    fun updateUserToEdit(user: User) {
        _userToEdit.value = user
    }
    var oldCongregation: CongregationGroup? = null
    var oldWmrcGroup: WmrcGroupData? = null

    var updateWmrcContactsOfAllUsers: Boolean? = null
    var autoUpdateWmrcForThisUser: Boolean? = null

    private val _selectedTab = MutableStateFlow<TabInfo>(TabInfo.UserProfile)
    val selectedTab: StateFlow<TabInfo> = _selectedTab.asStateFlow()

    fun updateSelectedTab(tab: TabInfo) {
        _selectedTab.value = tab
    }

    val personalInfoViewModel = PersonalInformationViewModel(true, getAllStatesUseCase)
    val loginInfoViewModel = LoginInformationViewModel(true, getRolesUseCase, checkUsernameAvailabilityUseCase)
    val otherInfoViewModel =
        OtherInformationViewModel(true, getCongregationGroupsUseCase, getWmrcGroupUseCase, getGroupsWmrcUseCase, getDivisionAccessUseCase, getTempDivisionAccessUseCase)
    val churchDirectoryLoginsViewModel = ChurchDirectoryLoginsViewModel(
        getChurchDirectoryLoginsUseCase,
        deleteChurchDirectoryLoginUseCase,
        userId = userId
    )
    val userAssignedAppsViewModel = UserAssignedAppsViewModel(
        getUserAssignedAppsUseCase,
        userId = userId
    )
    val rulesSpecificToUserViewModel =
        RulesSpecificToUserViewModel(getUserRulesUseCase, userId = userId)
    val userContactsViewModel = UserContactsViewModel(
        getUserContactsUseCase,
        updateUserContactUseCase,
        updateContactUseCase,
        removeUserContactUseCase,
        userId = userId
    )

    init {
        getLoginHistory()
        getAllStatesList()
        // if admin is logged in fetch all congregations
        if(AppState.currentUser.value?.role == UserType.ADMIN.label){
            getCongregationGroupsList()
        }else{
            getCongregationGroupsWmrc(userId)
        }
//        getDivisionAccess(userId)
    }

    private fun getLoginHistory() {
        viewModelScope.launch {
//            _uiEvent.emit(DefaultUiEvent.Loading)
            getLoginHistoryUseCase.invoke(pagination = "false", userId = userId.toString())
                .onSuccess {
                    loginInfoViewModel.loginInfo =
                        loginInfoViewModel.loginInfo.copy(lastMonthLoginHistory = it.size.toString())
                }
                .onFailure {
//                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private fun getAllStatesList() {
        personalInfoViewModel.setStatesListState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getAllStatesUseCase.invoke().onSuccess {
                personalInfoViewModel.setStatesListState(DataState.Success, it)
                getRolesList()
            }.onFailure {
                personalInfoViewModel.setStatesListState(
                    DataState.Error(it.message ?: ""),
                    emptyList()
                )
            }
        }
    }

    private fun getRolesList() {
        viewModelScope.launch {
            getRolesUseCase.invoke(false).onSuccess {
                loginInfoViewModel.setRolesState(DataState.Success, it)
                getUserDetail()
            }.onFailure {
                loginInfoViewModel.setRolesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }


    private fun getUserDetail() {
        viewModelScope.launch {
//            _uiEvent.emit(DefaultUiEvent.Loading)
            getUserDetailUseCase.invoke(userId = userId, primaryCongregation = "Y")
                .onSuccess { data ->
                    if (data.isEmpty()){
                        _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("User details are empty!"))
                    }else{
                        data.first().groupId?.let {
                            getUserWmrcCongregationGroupsList(it, data.first().groupContactWmrc?.type)
                        }
                        data.first().user?.let { user ->
                            oldUsername.value = user.userName
//                            if(
//                                (AppState.currentUser.value?.role == UserType.ADMIN.label || AppState.currentUser.value?.role == UserType.WMRC.label)
//                                && user.roleId == UserType.WMRC.id
//                                ){
//                                getDivisionAccess(userId)
//                            }
                            if( AppState.currentUser.value?.role == UserType.ADMIN.label ||
                                (AppState.currentUser.value?.role == UserType.WMRC.label && user.roleId == UserType.WMRC.id)
                                ){
                                getDivisionAccess(userId)
                                getTempDivisionAccess(userId)
                            }
                            updateUserToEdit(user)
                            otherInfoViewModel.otherInfo = otherInfoViewModel.otherInfo.copy(
                                billableDevice = "",
                                autoDeviceBilling = user.billableYn == "1",
                                note = user.note ?: "",
                            )

                            personalInfoViewModel.userInfo = personalInfoViewModel.userInfo.copy(
                                userId = userId,
                                createdDate = user.createdAt,
                                fullName = user.name ?: "",
                                companyName = user.companyName ?: "",
                                email = user.email ?: "",
                                address = user.address ?: "",
                                city = user.city ?: "",
                                zipCode = user.zipCode ?: "",
                                primaryPhone = unformatPhoneNumber(user.phone ?: ""),
                                secondaryPhone = unformatPhoneNumber(user.cell ?: ""),
                                state = personalInfoViewModel.statesListState.value.statesList.find { it.abbreviation == user.state }
                            )

                            loginInfoViewModel.loginInfo = loginInfoViewModel.loginInfo.copy(
                                userName = user.userName ?: "",
                                userType = loginInfoViewModel.userTypesListState.value.userTypesList.find { it.id == user.roleId }
                            )
                        }
                        data.first().group?.let {
                            Log.d("MainClass", "onFailure congregationGroup = ${data.first().group}")
                            oldCongregation = data.first().group
                            otherInfoViewModel.otherInfo =
                                otherInfoViewModel.otherInfo.copy(congregationGroup = data.first().group)
                        }
                    }

                }
                .onFailure {
                    Log.d("MainClass", "onFailure UserDetail = ${it.message}")
//                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private fun getUserWmrcCongregationGroupsList(groupId: Int, fallbackWMRCType: String?) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getWmrcCongregationsUseCase.invoke(groupId = groupId, userId = userId)
                .onSuccess { wmrcGroupsList ->
                    var selectedGroup =
                        wmrcGroupsList.find { it.type == it.groupLinking?.groupContactWmrc?.type }

                    if (selectedGroup == null && fallbackWMRCType != null) {
                        selectedGroup = WmrcGroupData(fallbackWMRCType)
                    }
                    oldWmrcGroup = selectedGroup
                    Log.d("MainClass", "onFailure WmrcGroup = $selectedGroup")
                    otherInfoViewModel.otherInfo =
                        otherInfoViewModel.otherInfo.copy(wmrcGroup = selectedGroup)
                    otherInfoViewModel.setWmrcGroupsState(DataState.Success, wmrcGroupsList, false)
                    _uiEvent.emit(DefaultUiEvent.Success)
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
                }
        }
    }

    private fun getCongregationGroupsList() {
        otherInfoViewModel.setCongregationGroupsState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getCongregationGroupsUseCase.invoke(
                GetCongregationGroupsRequest(
                    activeYN = "Y",
                    "false",
                    "CONGREGATION",
                    sort = "name_tx",
                    order = "asc"
                )
            ).onSuccess {
//                otherInfoViewModel.tempDivisionList.addAll(it)
                otherInfoViewModel.setCongregationGroupsState(DataState.Success, it)
//                getTempDivisionAccess()
            }.onFailure {
                otherInfoViewModel.setCongregationGroupsState(
                    DataState.Error(it.message ?: ""),
                    emptyList()
                )
            }
        }
    }

    private fun getCongregationGroupsWmrc(userId: Int) {
        otherInfoViewModel.setCongregationGroupsState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getGroupsWmrcUseCase.invoke(userId)
                .onSuccess {
                    otherInfoViewModel.setCongregationGroupsState(DataState.Success, it)
                }
                .onFailure {
                otherInfoViewModel.setCongregationGroupsState(
                    DataState.Error(it.message ?: ""),
                    emptyList()
                )
            }
        }
    }

    /*
    private fun getTempDivisionAccess() {
        viewModelScope.launch {
            getTempDivisionUseCase.invoke(userId = userId)
                .onSuccess { data ->
                    val groupIdsInTempAccess = data.mapNotNull { it.groupId }.toSet()
                    val selectedTempAccessGroups =
                        otherInfoViewModel.tempDivisionList.filter { it.groupId != null && it.groupId in groupIdsInTempAccess }
                    otherInfoViewModel.otherInfo =
                        otherInfoViewModel.otherInfo.copy(temporaryDivisionAccess = selectedTempAccessGroups)
                    otherInfoViewModel.updateTempDivisionList()
                }
                .onFailure {
                }
        }
    }
    */
    private fun getDivisionAccess(userId: Int) {
        otherInfoViewModel.setDivisionAccessState(DataState.Loading, null)
        viewModelScope.launch {
            getDivisionAccessUseCase.invoke(userId).onSuccess { result ->
                if (result.selected.isNotEmpty()) {
                    otherInfoViewModel.otherInfo = otherInfoViewModel.otherInfo.copy(divisionAccess = result.selected)
                    // Filter out already selected divisions based on 'value'
                    val selectedValues = result.selected.mapNotNull { division -> division.value }.toSet()
                    otherInfoViewModel.divisionAccessList.addAll(
                        result.allGroups.filter { group -> group.value !in selectedValues }
                    )
                } else {
                    // No selections yet, add all groups
                    otherInfoViewModel.divisionAccessList.addAll(result.allGroups)
                }
                otherInfoViewModel.setDivisionAccessState(DataState.Success, result)
            }.onFailure {
                otherInfoViewModel.setDivisionAccessState(DataState.Error(it.message ?: ""), null)
            }
        }
    }

    private fun getTempDivisionAccess(userId: Int) {
        otherInfoViewModel.setTempDivisionAccessState(DataState.Loading, null)
        viewModelScope.launch {
            getTempDivisionAccessUseCase.invoke(userId).onSuccess { result ->
                if (result.selected.isNotEmpty()) {
                    otherInfoViewModel.otherInfo = otherInfoViewModel.otherInfo.copy(tempDivisionAccess = result.selected)
                    // Filter out already selected divisions based on 'value'
                    val selectedValues = result.selected.mapNotNull { division -> division.value }.toSet()
                    otherInfoViewModel.tempDivisionAccessList.addAll(
                        result.allGroups.filter { group -> group.value !in selectedValues }
                    )
                } else {
                    // No selections yet, add all groups
                    otherInfoViewModel.tempDivisionAccessList.addAll(result.allGroups)
                }
                otherInfoViewModel.setTempDivisionAccessState(DataState.Success, result)
            }.onFailure {
                otherInfoViewModel.setTempDivisionAccessState(DataState.Error(it.message ?: ""), null)
            }
        }
    }

    fun deleteUser() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteUserUseCase.invoke(userId = userId)
                .onSuccess { result ->
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
                }
        }
    }

    fun relocateUser(congregation: Int?, type: String?) {
        viewModelScope.launch {
            _relocateUiEvent.emit(DefaultUiEvent.Loading)
            relocateUserUseCase.invoke(userId = userId, congregation = congregation, type = type)
                .onSuccess { result ->
                    _relocateUiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
                }
                .onFailure {
                    _relocateUiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
                }
        }
    }

    fun isNewPasswordValid(): Boolean{
        return (EmailValidator().validate(personalInfoViewModel.userInfo.email).isValid &&
                loginInfoViewModel.loginInfo.userName.isNotEmpty() &&
                loginInfoViewModel.loginInfo.password.isNotEmpty())
    }

    fun emailNewPassword() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            emailNewPasswordUseCase.invoke(
                EmailNewPasswordRequest(
                    userId = userId,
                    emailTo = personalInfoViewModel.userInfo.email,
                    forceChangePass = 1,
                    name = personalInfoViewModel.userInfo.fullName.ifEmpty { userToEdit.value.name },
                    password = loginInfoViewModel.loginInfo.password,
                    username = loginInfoViewModel.loginInfo.userName
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(it))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }
    fun updateUser(context: Context) {
//        if (!validateForm(context)) {
//            return
//        }

        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            if (!validateForm(context)) {
                _uiEvent.emit(DefaultUiEvent.Success)
                showLoader.value = false
                return@launch
            }
            updateUserUseCase.invoke(
                userId = userToEdit.value.userId ?: 0,
                body = UpdateUserRequest(
                    activeYn = userToEdit.value.activeYn,
                    address = personalInfoViewModel.userInfo.address,
                    wmrcGroup = otherInfoViewModel.otherInfo.wmrcGroup?.type,
                    billableYn = if (otherInfoViewModel.otherInfo.autoDeviceBilling) "1" else "0",
                    cell = formatPhoneNumber(personalInfoViewModel.userInfo.secondaryPhone),
                    city = personalInfoViewModel.userInfo.city,
                    company = personalInfoViewModel.userInfo.companyName,
                    congregation = otherInfoViewModel.otherInfo.congregationGroup?.groupId ?: 0,
                    deviceBillType = userToEdit.value.deviceBillType,
//                    divisionAccess = otherInfoViewModel.otherInfo.temporaryDivisionAccess.mapNotNull { it.groupId },
                    divisionAccess = otherInfoViewModel.otherInfo.divisionAccess.mapNotNull { it.value },
                    backupDivisionAccess = otherInfoViewModel.otherInfoState.value.divisionAccess?.selected?.mapNotNull { it.value } ?: emptyList(),
                    updateCongregationUsersContacts = updateWmrcContactsOfAllUsers,
                    updateUserContact = autoUpdateWmrcForThisUser,
                    email = personalInfoViewModel.userInfo.email,
                    name = personalInfoViewModel.userInfo.fullName,
                    note = otherInfoViewModel.otherInfo.note,
                    phone = formatPhoneNumber(personalInfoViewModel.userInfo.primaryPhone),
                    roleName = loginInfoViewModel.loginInfo.userType?.name,
                    role = loginInfoViewModel.loginInfo.userType,
                    roleId = loginInfoViewModel.loginInfo.userType?.id,
                    password = if (loginInfoViewModel.loginInfo.password == "") null else loginInfoViewModel.loginInfo.password,
                    confirmPassword = if (loginInfoViewModel.loginInfo.confirmPassword == "") null else loginInfoViewModel.loginInfo.confirmPassword,
                    state = personalInfoViewModel.userInfo.state?.abbreviation,
                    wmrcType = otherInfoViewModel.otherInfo.wmrcGroup?.type,
                    userId = userToEdit.value.userId,
                    username = loginInfoViewModel.loginInfo.userName,
                    zip = personalInfoViewModel.userInfo.zipCode,
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("User updated successfully"))
            }.onFailure {

                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }

    fun validateForm(context: Context): Boolean {
        loginInfoViewModel.validateForm.value = true
        personalInfoViewModel.validateForm.value = true
        otherInfoViewModel.validateForm.value = true

        val personalInfoValidation : ValidationResult<UserPersonalInfo> = personalInfoViewModel.userInfo.validateAndFindInvalidField(context)
        personalInfoValidation.focusFieldKey?.let {
            personalInfoViewModel.requestFocus(it)
            return false
        }
        val loginInfoValidation : ValidationResult<UserLoginInfo> = loginInfoViewModel.loginInfo.validateMeWithoutPassword(context)
        loginInfoValidation.focusFieldKey?.let {
            loginInfoViewModel.requestFocus(it)
            return false
        }

        loginInfoViewModel.usernameError.value?.let {
            loginInfoViewModel.requestFocus("userName")
            return false
        }

        val otherInfo = otherInfoViewModel.otherInfo.validateAndFindInvalidField(context)
        otherInfo.focusFieldKey?.let {
            otherInfoViewModel.requestFocus(it)
            return false
        }

        return true
        /*
        return (personalInfoViewModel.userInfo.validateMe() != null
                && loginInfoViewModel.loginInfo.validateMeWithoutPassword() != null
                && otherInfoViewModel.otherInfo.validateMe() != null)
                */
    }


}