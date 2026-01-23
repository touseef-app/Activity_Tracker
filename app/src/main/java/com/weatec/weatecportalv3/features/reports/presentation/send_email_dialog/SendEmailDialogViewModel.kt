package com.weatec.weatecportalv3.features.reports.presentation.send_email_dialog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.features.reports.domain.usecase.SendEmailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SendEmailDialogViewModel @Inject constructor(
    private val sendEmailUseCase: SendEmailUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(false)
    // Email input state
    var email by mutableStateOf("")
        private set

    fun onEmailChanged(value: String) {
        email = value
    }

    // Submit attempt (for showing validation errors)
    var submitAttempted by mutableStateOf(false)
        private set

    // Loading / success / error state for sending email
    private val _sendEmailState = mutableStateOf<DataState>(DataState.Idle)
    val sendEmailState = _sendEmailState

    private val validator = EmailValidator()

    val isEmailValid: Boolean
        get() = validator.validate(email).isValid

    // Called when the user clicks "Send"
    fun onConfirm(file: File, title: String) {
        submitAttempted = true
        viewModelScope.launch {
            _sendEmailState.value = DataState.Loading

            sendEmailUseCase.invoke(file, email.trim(), title)
                .onSuccess { result ->
                    _sendEmailState.value = DataState.SuccessWithMessage(result)
                }
                .onFailure { error ->
                    _sendEmailState.value = DataState.Error(error.message ?: "No record found")
                }
        }
    }

    // Optional: reset state after dialog is dismissed
    fun reset() {
        email = ""
        submitAttempted = false
        _sendEmailState.value = DataState.Idle
    }

}

