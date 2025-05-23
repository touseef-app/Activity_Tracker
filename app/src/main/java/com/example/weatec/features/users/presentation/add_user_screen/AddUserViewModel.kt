package com.example.weatec.features.users.presentation.add_user_screen

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.users.domain.use_case.GetGroupFilterUseCase
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcGroupUseCase
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AddUserViewModel @Inject constructor(
    private val getRolesUseCase: GetRolesUseCase,
    private val getGroupFilterUseCase: GetGroupFilterUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {

    private var _addUserState = MutableStateFlow(AddUserState())
    val addUserState = _addUserState.asStateFlow()

    val personalInfoViewModel = PersonalInformationViewModel(getAllStatesUseCase)
    val loginInfoViewModel = LoginInformationViewModel(getRolesUseCase)
    val otherInfoViewModel = OtherInformationViewModel(getGroupFilterUseCase,getWmrcGroupUseCase)

    init {
        Log.d("MainClass","AddUserViewModel init called")
    }

}

data class AddUserState(
val abc : String = ""
)