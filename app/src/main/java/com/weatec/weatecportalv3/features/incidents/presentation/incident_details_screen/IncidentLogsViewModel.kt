package com.weatec.weatecportalv3.features.incidents.presentation.incident_details_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.incidents.data.IncidentLog
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentLogsRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentLogsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentLogsWOPaginationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class IncidentLogsViewModel @Inject constructor(
    private val getIncidentLogsUseCase: GetIncidentLogsUseCase,
    private val getIncidentLogsWOPaginationUseCase: GetIncidentLogsWOPaginationUseCase,
) : ViewModel() {

    private var _dataState = MutableStateFlow(LogsState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()


    private var offset: Int = 0
    private var total: Int = 1

    private var _incidentId: Int? = null
    private var _pagination: Boolean = false


    init {

    }


    fun loadNextPage() {
        if (offset < total && _dataState.value.logsState != DataState.Loading) {
            offset += GetIncidentLogsRequest().perPage
            getLogs()
        }
    }

    fun resetList(incidentId: Int? = null, pagination: Boolean = true) {
        _incidentId = incidentId
        _pagination = pagination
        offset = 0
        total = 0
        viewModelScope.launch {
            setLogsState(DataState.Idle, emptyList())
            if (incidentId != null) {
                getLogs()
            }
        }
    }

    private fun getLogs() {
        if (_pagination) {
            viewModelScope.launch {
                setLogsState(DataState.Loading, _dataState.value.logs)
                getIncidentLogsUseCase.invoke(
                    GetIncidentLogsRequest(
                        incidentId = _incidentId,
                        offset = offset,
                    )
                ).onSuccess { result ->
                    val logs = _dataState.value.logs + (result.data ?: emptyList())
                    total = result.totalRecords ?: 0
                    setLogsState(DataState.Success, logs)
                }.onFailure {
                    setLogsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        } else {
            viewModelScope.launch {
                setLogsState(DataState.Loading, _dataState.value.logs)
                getIncidentLogsWOPaginationUseCase.invoke(
                    GetIncidentLogsRequest(
                        incidentId = _incidentId,
                        pagination = "false"
                    )
                ).onSuccess { result ->
                    val logs = result
                    setLogsState(DataState.Success, logs)
                }.onFailure {
                    setLogsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setLogsState(state: DataState, data: List<IncidentLog>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(logsState = state, logs = data)
            }
        }
    }

    // Expose target index (could also be SharedFlow if it's one-time event)
    private val _scrollToIndex = MutableStateFlow<Int?>(null)
    val scrollToIndex: StateFlow<Int?> = _scrollToIndex

    fun requestScrollTo(index: Int) {
        _scrollToIndex.value = index
    }

    // optional: clear after consumed if you don’t want repeated scrolls
    fun clearScrollRequest() {
        _scrollToIndex.value = null
    }

}

data class LogsState(


    val logsState: DataState = DataState.Idle,
    val logs: List<IncidentLog> = emptyList(),


    )