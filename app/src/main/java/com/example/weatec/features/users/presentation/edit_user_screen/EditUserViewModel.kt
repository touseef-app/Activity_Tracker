package com.example.weatec.features.users.presentation.edit_user_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.example.weatec.features.contacts.domain.usecase.UpdateContactDetailsUseCase
import com.example.weatec.features.incidents.navigation.MyIncidentsList
import com.example.weatec.features.users.domain.use_case.DeleteChurchDirectoryLoginUseCase
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.users.domain.use_case.GetChurchDirectoryLoginsUseCase
import com.example.weatec.features.users.domain.use_case.GetGroupFilterUseCase
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.users.domain.use_case.GetUserContactsUseCase
import com.example.weatec.features.users.domain.use_case.GetUserRulesUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcGroupUseCase
import com.example.weatec.features.users.domain.use_case.RemoveUserContactUseCase
import com.example.weatec.features.users.domain.use_case.UpdateUserContactUseCase
import com.example.weatec.features.users.navigation.EditUser
import com.example.weatec.features.users.presentation.component.ChurchDirectoryLoginsViewModel
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import com.example.weatec.features.users.presentation.component.RulesSpecificToUserViewModel
import com.example.weatec.features.users.presentation.user_contacts_screen.UserContactsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class EditUserViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRolesUseCase: GetRolesUseCase,
    private val getGroupFilterUseCase: GetGroupFilterUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
    private val getAllStatesUseCase: GetAllStatesUseCase,
    private val getChurchDirectoryLoginsUseCase: GetChurchDirectoryLoginsUseCase,
    private val deleteChurchDirectoryLoginUseCase: DeleteChurchDirectoryLoginUseCase,
    private val getUserRulesUseCase: GetUserRulesUseCase,
    private val getUserContactsUseCase: GetUserContactsUseCase,
    private val updateUserContactUseCase: UpdateUserContactUseCase,
    private val removeUserContactUseCase: RemoveUserContactUseCase,
    private val updateContactUseCase: UpdateContactDetailsUseCase,
) : ViewModel() {
    val userId: Int = checkNotNull(savedStateHandle.toRoute<EditUser>().userId)

    private val _selectedTab = MutableStateFlow<TabInfo>(TabInfo.UserProfile)
    val selectedTab: StateFlow<TabInfo> = _selectedTab.asStateFlow()

    fun updateSelectedTab(tab: TabInfo) {
        _selectedTab.value = tab
    }

    val personalInfoViewModel = PersonalInformationViewModel(getAllStatesUseCase)
    val loginInfoViewModel = LoginInformationViewModel(getRolesUseCase)
    val otherInfoViewModel = OtherInformationViewModel(getGroupFilterUseCase,getWmrcGroupUseCase)
    val churchDirectoryLoginsViewModel = ChurchDirectoryLoginsViewModel(
        getChurchDirectoryLoginsUseCase,
        deleteChurchDirectoryLoginUseCase,
        userId = userId)
    val rulesSpecificToUserViewModel = RulesSpecificToUserViewModel(getUserRulesUseCase, userId = userId)
    val userContactsViewModel = UserContactsViewModel(getUserContactsUseCase, updateUserContactUseCase, updateContactUseCase, removeUserContactUseCase, userId = userId)

}