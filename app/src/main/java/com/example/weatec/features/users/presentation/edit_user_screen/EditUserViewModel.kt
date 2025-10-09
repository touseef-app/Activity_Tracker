package com.example.weatec.features.users.presentation.edit_user_screen

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.User
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.formatPhoneNumber
import com.example.weatec.core.utils.unformatPhoneNumber
import com.example.weatec.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import com.example.weatec.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.example.weatec.features.users.data.api.UpdateUserRequest
import com.example.weatec.features.users.domain.use_case.DeleteChurchDirectoryLoginUseCase
import com.example.weatec.features.users.domain.use_case.DeleteUserUseCase
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.users.domain.use_case.GetChurchDirectoryLoginsUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.example.weatec.features.users.domain.use_case.GetLoginHistoryUseCase
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.users.domain.use_case.GetTempDivisionUseCase
import com.example.weatec.features.users.domain.use_case.GetUserContactsUseCase
import com.example.weatec.features.users.domain.use_case.GetUserDetailUseCase
import com.example.weatec.features.users.domain.use_case.GetUserRulesUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcCongregationsUseCase
import com.example.weatec.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import com.example.weatec.features.users.data.api.EmailNewPasswordRequest
import com.example.weatec.features.users.domain.UserLoginInfo
import com.example.weatec.features.users.domain.UserPersonalInfo
import com.example.weatec.features.users.domain.ValidationResult
import com.example.weatec.features.users.domain.use_case.EmailNewPasswordUseCase
import com.example.weatec.features.users.domain.use_case.RelocateUserUseCase
import com.example.weatec.features.users.domain.use_case.RemoveUserContactUseCase
import com.example.weatec.features.users.domain.use_case.UpdateUserContactUseCase
import com.example.weatec.features.users.domain.use_case.UpdateUserUseCase
import com.example.weatec.features.users.navigation.EditUser
import com.example.weatec.features.users.presentation.component.ChurchDirectoryLoginsViewModel
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import com.example.weatec.features.users.presentation.component.RulesSpecificToUserViewModel
import com.example.weatec.features.users.presentation.user_contacts_screen.UserContactsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditUserViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRolesUseCase: GetRolesUseCase,
    private val getCongregationGroupsUseCase: GetCongregationGroupsUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
    private val getAllStatesUseCase: GetAllStatesUseCase,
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
) : ViewModel() {

    val userId: Int = checkNotNull(savedStateHandle.toRoute<EditUser>().userId)
    val showLoader = mutableStateOf(true)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _relocateUiEvent = MutableSharedFlow<DefaultUiEvent>()
    val relocateUiEvent = _relocateUiEvent.asSharedFlow()

//    val userId: Int = checkNotNull(savedStateHandle["userId"])

    var userToUpdate: User = User()

    private val _selectedTab = MutableStateFlow<TabInfo>(TabInfo.UserProfile)
    val selectedTab: StateFlow<TabInfo> = _selectedTab.asStateFlow()

    fun updateSelectedTab(tab: TabInfo) {
        _selectedTab.value = tab
    }

    val personalInfoViewModel = PersonalInformationViewModel(true, getAllStatesUseCase)
    val loginInfoViewModel = LoginInformationViewModel(true, getRolesUseCase)
    val otherInfoViewModel =
        OtherInformationViewModel(true, getCongregationGroupsUseCase, getWmrcGroupUseCase)
    val churchDirectoryLoginsViewModel = ChurchDirectoryLoginsViewModel(
        getChurchDirectoryLoginsUseCase,
        deleteChurchDirectoryLoginUseCase,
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
        getCongregationGroupsList()
    }

    private fun getLoginHistory() {
        viewModelScope.launch {
//            _uiEvent.emit(DefaultUiEvent.Loading)
            getLoginHistoryUseCase.invoke(pagination = "false", userId = userId.toString())
                .onSuccess {
                    loginInfoViewModel.loginInfo =
                        loginInfoViewModel.loginInfo.copy(lastMonthLoginHistory = it.size.toString())
                    Log.d("MainClass", "onSuccess Login history = ${it.size}")
                }
                .onFailure {
                    Log.d("MainClass", "onFailure Login history = ${it.message}")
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
                            getUserWmrcCongregationGroupsList(it)
                        }
                        data.first().user?.let { user ->
                            userToUpdate = user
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
                            otherInfoViewModel.otherInfo =
                                otherInfoViewModel.otherInfo.copy(congregationGroup = data.first().group)
                        }
                    }

                    Log.d("MainClass", "onSuccess UserDetail = ${data.size}")
                }
                .onFailure {
                    Log.d("MainClass", "onFailure UserDetail = ${it.message}")
//                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private fun getUserWmrcCongregationGroupsList(groupId: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getWmrcCongregationsUseCase.invoke(groupId = groupId, userId = userId)
                .onSuccess { wmrcGroupsList ->
                    val selectedGroup =
                        wmrcGroupsList.find { it.type == it.groupLinking?.groupContactWmrc?.type }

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
                GetCongregationGroupsRequest(activeYN = "Y", "false", "CONGREGATION", sort = "name_tx", order = "asc")
            ).onSuccess {
                otherInfoViewModel.tempDivisionList.addAll(it)
                otherInfoViewModel.setCongregationGroupsState(DataState.Success, it)
                getTempDivisionAccess()
            }.onFailure {
                otherInfoViewModel.setCongregationGroupsState(
                    DataState.Error(it.message ?: ""),
                    emptyList()
                )
            }
        }
    }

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
                    name = personalInfoViewModel.userInfo.fullName.ifEmpty { userToUpdate.name },
                    password = loginInfoViewModel.loginInfo.password,
                    username = loginInfoViewModel.loginInfo.userName
                 )).onSuccess {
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
                userId = userToUpdate.userId ?: 0,
                body = UpdateUserRequest(
                    activeYn = userToUpdate.activeYn,
                    address = personalInfoViewModel.userInfo.address,
                    wmrcGroup = otherInfoViewModel.otherInfo.wmrcGroup?.type,
                    billableYn = if (otherInfoViewModel.otherInfo.autoDeviceBilling) "1" else "0",
                    cell = formatPhoneNumber(personalInfoViewModel.userInfo.secondaryPhone),
                    city = personalInfoViewModel.userInfo.city,
                    company = personalInfoViewModel.userInfo.companyName,
                    congregation = otherInfoViewModel.otherInfo.congregationGroup?.groupId ?: 0,
                    deviceBillType = userToUpdate.deviceBillType,
                    divisionAccess = otherInfoViewModel.otherInfo.temporaryDivisionAccess.mapNotNull { it.groupId },
                    email = personalInfoViewModel.userInfo.email,
                    name = personalInfoViewModel.userInfo.fullName,
                    note = otherInfoViewModel.otherInfo.note,
                    phone = formatPhoneNumber(personalInfoViewModel.userInfo.primaryPhone),
                    roleName = loginInfoViewModel.loginInfo.userType?.name,
                    role = loginInfoViewModel.loginInfo.userType,
                    roleId = loginInfoViewModel.loginInfo.userType?.id,
                    password = if(loginInfoViewModel.loginInfo.password == "") null else loginInfoViewModel.loginInfo.password,
                    confirmPassword = if(loginInfoViewModel.loginInfo.confirmPassword == "") null else loginInfoViewModel.loginInfo.confirmPassword,
                    state = personalInfoViewModel.userInfo.state?.abbreviation,
                    wmrcType = otherInfoViewModel.otherInfo.wmrcGroup?.type,
                    userId = userToUpdate.userId,
                    username = loginInfoViewModel.loginInfo.userName,
                    zip = personalInfoViewModel.userInfo.zipCode,
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("User added successfully"))
            }.onFailure {

                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }

    suspend fun validateForm(context: Context): Boolean {
        personalInfoViewModel.focusField.value = null
        loginInfoViewModel.focusField.value = null
        otherInfoViewModel.focusField.value = null
            delay(500)
//        viewModelScope.launch {
//            Log.d("MainClass","EditUserVIewModel validateForm before")
//            delay(1500)
//            Log.d("MainClass","EditUserVIewModel validateForm after 1")
//        }
//        Log.d("MainClass","EditUserVIewModel validateForm after 2")
        loginInfoViewModel.validateForm.value = true
        personalInfoViewModel.validateForm.value = true
        otherInfoViewModel.validateForm.value = true

        val personalInfoValidation : ValidationResult<UserPersonalInfo> = personalInfoViewModel.userInfo.validateAndFindInvalidField(context)
        Log.d("MainClass","validateAndFindInvalidField 0 ${personalInfoValidation.focusFieldKey}, ${personalInfoViewModel.focusField.value}")
        personalInfoValidation.focusFieldKey?.let {
            personalInfoViewModel.focusField.value = it
            Log.d("MainClass","validateAndFindInvalidField 0 $it, ${personalInfoViewModel.focusField.value}")
            return false
        }
        val loginInfoValidation : ValidationResult<UserLoginInfo> = loginInfoViewModel.loginInfo.validateMeWithoutPassword(context)
        Log.d("MainClass","validateMeWithoutPassword 1 ${loginInfoValidation.focusFieldKey}, ${loginInfoViewModel.focusField.value}")
        loginInfoValidation.focusFieldKey?.let {
            loginInfoViewModel.focusField.value = it
            Log.d("MainClass","validateMeWithoutPassword 1 $it, ${loginInfoViewModel.focusField.value}")
            return false
        }

        val otherInfo = otherInfoViewModel.otherInfo.validateAndFindInvalidField(context)
        Log.d("MainClass","validateAndFindInvalidField 2 ${otherInfo.focusFieldKey}")
        otherInfo.focusFieldKey?.let {
            otherInfoViewModel.focusField.value = it
            return false
        }
        Log.d("MainClass","validateAndFindInvalidField 3")

        return true
        /*
        return (personalInfoViewModel.userInfo.validateMe() != null
                && loginInfoViewModel.loginInfo.validateMeWithoutPassword() != null
                && otherInfoViewModel.otherInfo.validateMe() != null)
                */
    }


}