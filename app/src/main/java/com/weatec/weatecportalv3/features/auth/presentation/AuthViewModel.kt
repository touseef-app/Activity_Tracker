package com.weatec.weatecportalv3.features.auth.presentation

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.features.auth.data.api.SignInInfo
import com.weatec.weatecportalv3.features.auth.domain.use_case.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
) : ViewModel() {

    private var _loginUiState: MutableSharedFlow<LoginUiEvent> = MutableSharedFlow()
    var loginUiState: SharedFlow<LoginUiEvent> = _loginUiState

    var userName =  mutableStateOf("")
    var password =  mutableStateOf("")
    var validateForm =  mutableStateOf(false)

    init {
        Log.d("ViewModel", "AuthViewModel init")
    }

    private fun updateLoginUiState(event: LoginUiEvent = LoginUiEvent.Idle){
        viewModelScope.launch {
            _loginUiState.emit(event)
        }
    }

    fun signInUser() {
        validateForm.value = true
        if(userName.value.isNotEmpty() && password.value.isNotEmpty()/*validateLoginForm(context = context, userName = userName, password = pass)*/){
            updateLoginUiState(LoginUiEvent.LoadingState)
            viewModelScope.launch(Dispatchers.IO) {

                signInUseCase.invoke(signInInfo = SignInInfo(
                    usernameTx = userName.value,
                    hashTx = password.value
                )
                )
                    .onSuccess {
                        updateLoginUiState(LoginUiEvent.LoggedInSuccessfully)
                    }.onFailure {
                        updateLoginUiState(LoginUiEvent.ShowError(errorMessage = it.message ?: "Login Failed"))
                    }
            }
        }
    }

/*    private fun validateLoginForm(context: Context, userName: String?, password: String?): Boolean{
        val ids = ArrayList<Int>()

        if (userName.isNullOrEmpty()){
            ids.add(R.string.fill_username_message)
        }
        if (password.isNullOrEmpty()){
            ids.add(R.string.fill_password_message)
        }
        if (ids.isNotEmpty()){
            var message = ""
            ids.forEachIndexed { index, i ->
                message += context.getString(i)
                message += "\n"
            }
            updateLoginUiState(LoginUiEvent.ShowValidationDialog(validationMessage = message))
            return false
        }else{
            return true
        }
    }*/

}
sealed class LoginUiEvent {
    data class ShowError(val errorMessage: String) : LoginUiEvent()
//    data class ShowValidationDialog(val validationMessage: String) : LoginUiEvent()
    data object LoggedInSuccessfully : LoginUiEvent()
    data object LoadingState : LoginUiEvent()
    data object Idle : LoginUiEvent()
}