package com.example.weatec.features.incidents.presentation.incident_details_screen

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.features.incidents.domain.use_case.GetIncidentCommentsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentDetailsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetPresetCommentsUseCase
import com.example.weatec.features.incidents.navigation.IncidentDetails
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.api.GetEventsRequest
import com.example.weatec.features.usage_record.domain.use_case.GetFilteredEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject


@HiltViewModel
class IncidentDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getIncidentDetailsUseCase: GetIncidentDetailsUseCase,
    private val getFilteredEventsUseCase: GetFilteredEventsUseCase,
    private val getIncidentCommentsUseCase: GetIncidentCommentsUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(IncidentDetailsState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()


    var bitmap = mutableStateOf<Bitmap?>(null)

    var newComment = mutableStateOf<String>("")

    init {
        val details = savedStateHandle.toRoute<IncidentDetails>()
        viewModelScope.launch {
            getDetails(details.id)
            getEvents(details.id)
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getIncidentDetailsUseCase.invoke(id).onSuccess {
                setDetailsState(it)
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private suspend fun setDetailsState(data: Incident) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(incident = data)
            }
        }
    }

    private fun getEvents(id: Int) {
        viewModelScope.launch {
            setEventsState(DataState.Loading, emptyList())
            getFilteredEventsUseCase.invoke(
                GetEventsRequest(
                    incidentId = id.toString(), pagination = "false"
                )
            ).onSuccess {
                setEventsState(DataState.Success, it.data ?: emptyList())
            }.onFailure {
                setEventsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setEventsState(state: DataState, data: List<Event>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(eventsState = state, events = data)
            }
        }
    }

    fun getComments() {
        if (_dataState.value.commentsState == DataState.Idle) {
            viewModelScope.launch {
                setCommentsState(DataState.Loading, emptyList())
                getIncidentCommentsUseCase.invoke(
                    _dataState.value.incident.incidentId ?: 0
                ).onSuccess {
                    setCommentsState(DataState.Success, it)
                }.onFailure {
                    setCommentsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setCommentsState(state: DataState, data: List<CommentData>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(commentsState = state, comments = data)
            }
        }
    }

}

data class IncidentDetailsState(

    val incident: Incident = Incident(),

    val eventsState: DataState = DataState.Loading,
    val events: List<Event> = emptyList(),

    val commentsState: DataState = DataState.Idle,
    val comments: List<CommentData> = emptyList(),

    )