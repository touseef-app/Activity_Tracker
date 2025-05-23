package com.example.weatec.features.users.presentation.edit_user_screen

import androidx.lifecycle.ViewModel
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.users.domain.use_case.GetGroupFilterUseCase
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcGroupUseCase
import com.example.weatec.features.users.presentation.component.LoginInformationViewModel
import com.example.weatec.features.users.presentation.component.OtherInformationViewModel
import com.example.weatec.features.users.presentation.component.PersonalInformationViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EditUserViewModel @Inject constructor(
    private val getRolesUseCase: GetRolesUseCase,
    private val getGroupFilterUseCase: GetGroupFilterUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {

    val personalInfoViewModel = PersonalInformationViewModel(getAllStatesUseCase)
    val loginInfoViewModel = LoginInformationViewModel(getRolesUseCase)
    val otherInfoViewModel = OtherInformationViewModel(getGroupFilterUseCase,getWmrcGroupUseCase)

}