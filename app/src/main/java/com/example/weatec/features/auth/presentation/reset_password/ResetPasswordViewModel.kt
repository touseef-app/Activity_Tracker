package com.example.weatec.features.auth.presentation.reset_password

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.auth.domain.ForgotPasswordInfo
import com.example.weatec.features.auth.domain.use_case.ForgotPasswordUseCase
import com.example.weatec.features.auth.domain.use_case.ResetPasswordUseCase
import com.example.weatec.features.auth.domain.use_case.VerifyOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase,
    ) : ViewModel() {
        init { }
    var showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)
    val password = mutableStateOf("")
    var token = ""
    val confirmPassword = mutableStateOf("")

    private var _resetPassState = MutableStateFlow(ResetPassState())
    val resetPassState = _resetPassState.asStateFlow()

    fun validateForm(){
        validateForm.value = true
        resetPassword()
    }
    private fun resetPassword() {
        updateResetPassState(DataState.Loading)
        viewModelScope.launch {
            resetPasswordUseCase.invoke(token, password.value)
                .onSuccess {
                    updateResetPassState(DataState.Success)
                }
                .onFailure {
                    updateResetPassState(DataState.Error(it.message ?: "Something went wrong"))
                }
        }
    }

    private fun updateResetPassState(state: DataState) {
        _resetPassState.update { it.copy( dataState = state) }
    }

}

data class ResetPassState(
    val dataState: DataState = DataState.Idle,
    )