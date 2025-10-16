package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.features.users.domain.UserPersonalInfo
import com.weatec.weatecportalv3.features.users.domain.use_case.GetAllStatesUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class PersonalInformationViewModel @Inject constructor(
    private val isUpdatingUser: Boolean = false,
    private val getAllStatesUseCase: GetAllStatesUseCase,
    ) : ViewModel() {
        init {
            viewModelScope.launch {
                delay(100)
                if (!isUpdatingUser){
                    getAllStatesList()
                }
            }
        }
    val validateForm = mutableStateOf(false)

    var userInfo by mutableStateOf(UserPersonalInfo())
    private val _focusField = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val focusField: SharedFlow<String> = _focusField

    fun requestFocus(key: String) {
        _focusField.tryEmit(key)
    }
    private var _statesListState = MutableStateFlow(StatesListState())
    val statesListState = _statesListState.asStateFlow()


    private fun getAllStatesList() {
        setStatesListState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getAllStatesUseCase.invoke().onSuccess {
                setStatesListState(DataState.Success, it)
            }.onFailure {
                setStatesListState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    fun setStatesListState(state: DataState, data: List<StateData>) {
        _statesListState.update {
            it.copy(dataState = state, statesList = data)
        }
    }

}



data class StatesListState(

    val dataState: DataState = DataState.Loading,
    val statesList: List<StateData> = emptyList(),

    )