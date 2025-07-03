package com.example.weatec

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.domain.PreferencesRepository
import com.example.weatec.core.domain.state.AppState
import com.example.weatec.core.domain.state.AppState.userToken
import com.example.weatec.core.domain.state.PermissionsManager
import com.example.weatec.core.domain.use_case.LogoutUseCase
import com.example.weatec.features.auth.domain.use_case.GetCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {
    private val _scope: CoroutineScope = viewModelScope
    private var _mainViewState: MutableStateFlow<MainViewState> =
        MutableStateFlow(MainViewState.Default)
    var mainViewState: MutableStateFlow<MainViewState> = _mainViewState

    init {
        println("MainViewModel init")

        preferencesRepository.getUserToken()
            .distinctUntilChanged()
            .onEach { userToken ->
                AppState.userToken = userToken.orEmpty()
                if (userToken.isNullOrEmpty()) {
                    updateMainViewState(MainViewState.LoggedOut)
                } else if (AppState.userToken.isNotEmpty()) {
                    getCurrentUser()
                } else {
                    updateMainViewState(MainViewState.LoggedOut)
                }
            }
            .launchIn(_scope)

//        preferencesRepository.run {
//            getUserToken()
////                .combine(getUser()) { userToken, currentUser ->
////                    Pair(userToken, currentUser)
////                }
//                    .onEach { userToken /*(userToken, currentUser)*/ ->
//                    AppState.userToken = userToken.orEmpty()
////                    AppState.setCurrentUser(currentUser)
//
////                    val viewState = when {
////                        userToken.isNullOrEmpty() -> MainViewState.LoggedOut
////                        else -> MainViewState.Loading
////                    }
////                    updateMainViewState(viewState)
//                    if (userToken.isNullOrEmpty()) {
//                        updateMainViewState(MainViewState.LoggedOut)
//                    } else if (AppState.userToken.isNotEmpty()) {
//                        getCurrentUser()
//                    } else {
//                        updateMainViewState(MainViewState.LoggedOut)
//                    }
//                }
//                .launchIn(_scope)
//        }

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

    private fun getCurrentUser() {
        viewModelScope.launch {
            getCurrentUserUseCase.invoke()
                .onSuccess {
                    it.currentUser?.let {
                        AppState.setCurrentUser(it)
                    }
                    it.permissions?.let {
                        PermissionsManager.setCurrentUserPermissions(it)
                    }
                    updateMainViewState(MainViewState.LoggedIn)
                }
                .onFailure {
                    println("Logout -> Failed: ${it.message}")
                    updateMainViewState(MainViewState.LoggedOut)
                }
        }
    }

    fun logOutUser() {
        viewModelScope.launch(Dispatchers.IO) {
            logoutUseCase.invoke()
                .onSuccess {
                    println("Logout -> Success: $it")
                    PermissionsManager.setCurrentUserPermissions(emptyList())
                    updateMainViewState(MainViewState.LoggedOut)
                }
                .onFailure {
                    println("Logout -> Failed: ${it.message}")
                    updateMainViewState(MainViewState.LoggedOut)
                }
        }
    }


}

sealed class MainViewState {
    data object Default : MainViewState()
    data object LoggedIn : MainViewState()
    data object LoggedOut : MainViewState()
}