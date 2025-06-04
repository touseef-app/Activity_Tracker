package com.example.weatec.features.incidents.presentation.preset_comments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.features.dashboard.data.api.CommentData
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.features.incidents.domain.use_case.GetIncidentCommentsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetIncidentDetailsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetPresetCommentsUseCase
import com.example.weatec.features.incidents.navigation.IncidentDetails
import com.example.weatec.features.incidents.presentation.incident_details_screen.IncidentDetailsState
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.domain.use_case.GetFilteredEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class PresetCommentsViewModel @Inject constructor(
    private val getPresetCommentsUseCase: GetPresetCommentsUseCase
) : ViewModel() {

    private var _dataState = MutableStateFlow(PresetCommentsState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()

    init {
        viewModelScope.launch {
            getPresetComments()
        }
    }

    private fun getPresetComments() {
        if (_dataState.value.presetCommentsState == DataState.Idle) {
            viewModelScope.launch {
                setPresetCommentsState(DataState.Loading, emptyList())
                getPresetCommentsUseCase.invoke().onSuccess {
                    setPresetCommentsState(DataState.Success, it)
                }.onFailure {
                    setPresetCommentsState(DataState.Error(it.message ?: ""), emptyList())
                }
            }
        }
    }

    private suspend fun setPresetCommentsState(state: DataState, data: List<PresetComment>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(presetCommentsState = state, presetComments = data)
            }
        }
    }

}

data class PresetCommentsState(


    val presetCommentsState: DataState = DataState.Idle,
    val presetComments: List<PresetComment> = emptyList(),

    )