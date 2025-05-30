package com.example.weatec.features.auth.presentation.forgotpassword

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import com.example.weatec.features.auth.domain.use_case.ForgotPasswordUseCase
import com.example.weatec.features.dashboard.presentation.dashboard.DashboardState
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.domain.UserPersonalInfo
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    ) : ViewModel() {
        init {
            viewModelScope.launch {
                delay(100)
//            getAllStatesList()
            }
        }
    var showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    private var _forgotPassState = MutableStateFlow(ForgotPassState())
    val forgotPassState = _forgotPassState.asStateFlow()

    var forgotPasswordInfo by mutableStateOf(ForgotPasswordInfo())
    val recoveryOptions = listOf("Email", "Phone")
    val phonesList = listOf("717 821-0659", "717 821-0659")

    private fun forgotPassword() {
        updateForgotPassState(DataState.Loading)
        viewModelScope.launch {
            forgotPasswordUseCase.invoke(
                username = forgotPasswordInfo.userName,
                phone = forgotPasswordInfo.phone ?: "",
                email = forgotPasswordInfo.email,
                resendToken = false
                )
                .onSuccess {
                    updateForgotPassState(DataState.Success)
                }
                .onFailure {
                    updateForgotPassState(DataState.Error(it.message ?: "Something went wrong"))
                }
        }
    }

    private fun updateForgotPassState(state: DataState) {
        _forgotPassState.update { it.copy(sendOtpDataState = state) }
    }

}


data class ForgotPassState(
    val sendOtpDataState: DataState = DataState.Idle,

    val recoveryOptionsDataState: DataState = DataState.Idle,
    val recoveryOptionsList: List<String> = emptyList(),
    )