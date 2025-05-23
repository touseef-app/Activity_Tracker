package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class PersonalInformationViewModel @Inject constructor(
    private val getAllStatesUseCase: GetAllStatesUseCase,
    ) : ViewModel() {
        init {
            viewModelScope.launch {
                delay(100)
            getAllStatesList()
            }
        }

    var userInfo by mutableStateOf(UserPersonalInfo())

    private var _statesListState = MutableStateFlow(StatesListState())
    val statesListState = _statesListState.asStateFlow()


    fun requiredFieldValidation(value : String): String?{
        return if (value.isEmpty()) {
            "Field is required"
        } else {
            null
        }
    }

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
    private fun setStatesListState(state: DataState, data: List<StateData>) {
        _statesListState.update {
            it.copy(dataState = state, statesList = data)
        }
    }

}


data class UserPersonalInfo(
    val fullName: String = "",
    val companyName: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "",
    val zipCode: String = "",
    val primaryPhone: String = "",
    val secondaryPhone: String = "",
    val state: StateData = StateData()
){
    fun validateMe(){

    }
}

data class StatesListState(

    val dataState: DataState = DataState.Loading,
    val statesList: List<StateData> = emptyList(),

)
    data class FormFieldUiState<T>(
    val value: T,
    val error: String? = null
)