package com.weatec.weatecportalv3.features.auth.presentation.reset_password

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.ConfirmPasswordValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.PasswordValidator
import com.weatec.weatecportalv3.features.auth.domain.use_case.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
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

    private val _focusField = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val focusField: SharedFlow<String> = _focusField

    fun requestFocus(key: String) {
        _focusField.tryEmit(key)
    }

    private var _resetPassState = MutableStateFlow(ResetPassState())
    val resetPassState = _resetPassState.asStateFlow()

    fun validateForm(context: Context){
        validateForm.value = true
        when{
            !NotEmptyValidator("").validate(password.value).isValid -> {
                requestFocus(context.getString(R.string.password))
                return
            }
            !PasswordValidator(false, context.getString(R.string.password)).validate(password.value).isValid -> {
                requestFocus(context.getString(R.string.password))
                return
            }

            !ConfirmPasswordValidator(/*false, */password.value).validate(confirmPassword.value).isValid -> {
                requestFocus(context.getString(R.string.reenter_password))
                return
            }
            else -> {
                resetPassword()
            }
        }
    }
    private fun resetPassword() {
        updateResetPassState(DataState.Loading)
        viewModelScope.launch {
            resetPasswordUseCase.invoke(token, password.value)
                .onSuccess {
                    updateResetPassState(DataState.SuccessWithMessage("Password updated successfully!"))
                }
                .onFailure {
                    updateResetPassState(DataState.Error(it.message ?: "Something went wrong"))
                }
        }
    }

    fun updateResetPassState(state: DataState) {
        _resetPassState.update { it.copy( dataState = state) }
    }

}

data class ResetPassState(
    val dataState: DataState = DataState.Idle,
    )