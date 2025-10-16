package com.weatec.weatecportalv3.features.usage_record.presentation.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.usage_record.data.EventCategory
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.EventLog
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventCategoriesUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventLogsUseCase
import com.weatec.weatecportalv3.features.usage_record.domain.use_case.GetEventRulesUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class EventUsageInfoViewModel @AssistedInject constructor(
    private val getEventCategoriesUseCase: GetEventCategoriesUseCase,
    private val getEventRulesUseCase: GetEventRulesUseCase,
    private val getEventLogsUseCase: GetEventLogsUseCase,
    @Assisted private val event: Event,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(event: Event): EventUsageInfoViewModel
    }

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(UsageRecordInfoState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        viewModelScope.launch {
            setDetailsState(event)
        }
    }

    private suspend fun setDetailsState(data: Event) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(event = data)
            }
        }
    }

    fun getCategories() {
        if (_dataState.value.eventCategoriesState == DataState.Idle) {
            viewModelScope.launch {
                setCategoriesState(DataState.Loading, emptyList())
                getEventCategoriesUseCase.invoke(event.eventId ?: 0)
                    .onSuccess {
                        setCategoriesState(DataState.Success, it)
                    }
                    .onFailure {
                        setCategoriesState(DataState.Error(it.message ?: ""), emptyList())
                    }
            }
        }
    }

    private suspend fun setCategoriesState(state: DataState, data: List<EventCategory>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(eventCategoriesState = state, eventCategories = data)
            }
        }
    }

    fun getRules() {
        if (_dataState.value.eventRulesState == DataState.Idle) {
            viewModelScope.launch {
                setRulesState(DataState.Loading, emptyList())
                getEventRulesUseCase.invoke(event.eventId ?: 0)
                    .onSuccess {
                        setRulesState(DataState.Success, it)
                    }
                    .onFailure {
                        setRulesState(DataState.Error(it.message ?: ""), emptyList())
                    }
            }
        }
    }

    private suspend fun setRulesState(state: DataState, data: List<Rule>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(eventRulesState = state, eventRules = data)
            }
        }
    }

    fun getLogs() {
        if (_dataState.value.eventLogsState == DataState.Idle) {
            viewModelScope.launch {
                setLogsState(DataState.Loading, emptyList())
                getEventLogsUseCase.invoke(event.eventId ?: 0)
                    .onSuccess {
                        setLogsState(DataState.Success, it)
                    }
                    .onFailure {
                        setLogsState(DataState.Error(it.message ?: ""), emptyList())
                    }
            }
        }
    }

    private suspend fun setLogsState(state: DataState, data: List<EventLog>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(eventLogsState = state, eventLogs = data)
            }
        }
    }

}

data class UsageRecordInfoState(

    val event: Event = Event(),

    val eventCategoriesState: DataState = DataState.Idle,
    val eventCategories: List<EventCategory> = emptyList(),

    val eventRulesState: DataState = DataState.Idle,
    val eventRules: List<Rule> = emptyList(),

    val eventLogsState: DataState = DataState.Idle,
    val eventLogs: List<EventLog> = emptyList(),

    )