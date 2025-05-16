package com.example.weatec

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.api.ApiResource
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.domain.use_case.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val preferencesRepository: PreferencesRepository
): ViewModel(){
    private val _scope: CoroutineScope = viewModelScope
    private var _mainViewState: MutableStateFlow<MainViewState> = MutableStateFlow(MainViewState.Default)
    var mainViewState: MutableStateFlow<MainViewState> = _mainViewState

    init {
        Log.d("MainClass", "MainViewModel init")
        preferencesRepository.run {
            getUserToken()
                .combine(getUser()) { userToken, currentUser ->
                    Pair(userToken, currentUser)
                }.onEach { (userToken, currentUser) ->
                    AppState.userToken = userToken.orEmpty()
                    AppState.setCurrentUser(currentUser)
                    Log.d("MainClass", "MainViewModel userToken = $userToken User = ${currentUser.name} appState = ${AppState.currentUser.value?.name}")

                    val viewState = when {
                        userToken.isNullOrEmpty() -> MainViewState.LoggedOut
                        else -> MainViewState.LoggedIn
                    }

                    updateMainViewState(viewState)
                }
                .launchIn(_scope)
        }

        /*viewModelScope.launch(Dispatchers.IO) {
            preferencesRepository.getUserToken()
                .collectLatest { userToken ->
                    AppState.userToken = userToken ?: ""
                    Log.d("MainClass", "MainViewModel userToken = $userToken")
                    val viewState = when {
                        userToken.isNullOrEmpty() -> MainViewState.LoggedOut
                        else -> MainViewState.LoggedIn
                    }
                    withContext(Dispatchers.Main) {
                        updateMainViewState(viewState)
                    }
                }
            preferencesRepository.getUser().collectLatest { currentUser ->
                AppState.currentUser = currentUser
            }
        }*/


        /*preferencesRepository.getUserToken()
            .flowOn(Dispatchers.IO)
            .onEach { userToken ->
                AppState.userToken = userToken ?: ""
                val viewState = when {
                    userToken.isNullOrEmpty() -> MainViewState.LoggedOut
                    else -> MainViewState.LoggedIn
                }
                Log.d("MainClass", "Going to call.. $viewState")
                updateMainViewState(viewState)
            }
            .launchIn(_scope)*/
    }

    private fun updateMainViewState(state: MainViewState) {
        val current = _mainViewState.value
        if (current != state) {
            Log.d("MainClass", "Updating mainViewState = $state")
            _mainViewState.value = state

        } else {
            Log.d("MainClass", "State is already $state, skipping update")
        }
    }

    fun logOutUser() {
        viewModelScope.launch(Dispatchers.IO) {
            logoutUseCase.invoke()
                .onSuccess {
                    println("Logout -> Success: $it")
                }
                .onFailure {
                    println("Logout -> Failed: ${it.message}")
                }
        }
    }



}
sealed class MainViewState {
    data object Default : MainViewState()
    data object LoggedIn : MainViewState()
    data object LoggedOut : MainViewState()
}