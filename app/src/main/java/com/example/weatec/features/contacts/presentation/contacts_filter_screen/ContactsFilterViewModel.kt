package com.example.weatec.features.contacts.presentation.contacts_filter_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.api.Role
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import com.example.weatec.features.users.domain.use_case.GetRolesUseCase
import com.example.weatec.features.users.presentation.users_filter_screen.UsersFilterState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsFilterViewModel @Inject constructor(
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(ContactsFilterState())
    val filtersState = _filtersState.asStateFlow()

    init {
        getStatesList()
    }


    private fun getStatesList() {
        viewModelScope.launch {
            getAllStatesUseCase.invoke().onSuccess {
                setRolesState(DataState.Success, it)
            }.onFailure {
                setRolesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setRolesState(state: DataState, data: List<StateData>) {
        _filtersState.update {
            it.copy(statesState = state, statesList = data)
        }
    }

}

data class ContactsFilterState(

    val statesState: DataState = DataState.Loading,
    val statesList: List<StateData> = emptyList(),
)