package com.example.weatec.features.usage_record.presentation.usage_record_details_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.api.User
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.usage_record.data.EventCategory
import com.example.weatec.features.usage_record.data.EventLog
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.domain.use_case.GetEventCategoriesUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventDetailsUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventLogsUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventRulesUseCase
import com.example.weatec.features.usage_record.navigation.UsageRecordDetails
import com.example.weatec.features.usage_record.presentation.UsageRecordFilterScreen.UsageRecordFilterState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UsageRecordDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEventDetailsUseCase: GetEventDetailsUseCase,
    private val getEventCategoriesUseCase: GetEventCategoriesUseCase,
    private val getEventRulesUseCase: GetEventRulesUseCase,
    private val getEventLogsUseCase: GetEventLogsUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(UsageRecordDetailsState())
    val dataState = _dataState.asStateFlow()

    init {
        val details = savedStateHandle.toRoute<UsageRecordDetails>()
        viewModelScope.launch {
            getDetails(details.id)
            getCategories(details.id)
            getRules(details.id)
            getLogs(details.id)
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getEventDetailsUseCase.invoke(id)
                .onSuccess {
                    setDetailsState(it)
                    _uiEvent.emit(DefaultUiEvent.Success)
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    private fun setDetailsState(data: UsageRecord) {
        _dataState.update {
            it.copy( record = data)
        }
    }

    private fun getCategories(id: Int) {
        viewModelScope.launch {
            setCategoriesState(DataState.Loading, emptyList())
            getEventCategoriesUseCase.invoke(id)
                .onSuccess {
                    setCategoriesState(DataState.Success, it)
                }
                .onFailure {
                    setCategoriesState(DataState.Error(it.message ?: ""), emptyList())
                }
        }
    }

    private fun setCategoriesState(state: DataState, data: List<EventCategory>) {
        _dataState.update {
            it.copy(eventCategoriesState = state, eventCategories = data)
        }
    }

    private fun getRules(id: Int) {
        viewModelScope.launch {
            setRulesState(DataState.Loading, emptyList())
            getEventRulesUseCase.invoke(id)
                .onSuccess {
                    setRulesState(DataState.Success, it)
                }
                .onFailure {
                    setRulesState(DataState.Error(it.message ?: ""), emptyList())
                }
        }
    }

    private fun setRulesState(state: DataState, data: List<EventRule>) {
        _dataState.update {
            it.copy(eventRulesState = state, eventRules = data)
        }
    }

    private fun getLogs(id: Int) {
        viewModelScope.launch {
            setLogsState(DataState.Loading, emptyList())
            getEventLogsUseCase.invoke(id)
                .onSuccess {
                    setLogsState(DataState.Success, it)
                }
                .onFailure {
                    setLogsState(DataState.Error(it.message ?: ""), emptyList())
                }
        }
    }

    private fun setLogsState(state: DataState, data: List<EventLog>) {
        _dataState.update {
            it.copy(eventLogsState = state, eventLogs = data)
        }
    }
}

data class UsageRecordDetailsState(

    val record: UsageRecord = UsageRecord(),

    val eventLogsState: DataState = DataState.Loading,
    val eventLogs: List<EventLog> = emptyList(),

    val eventCategoriesState: DataState = DataState.Loading,
    val eventCategories: List<EventCategory> = emptyList(),

    val eventRulesState: DataState = DataState.Loading,
    val eventRules: List<EventRule> = emptyList(),

)