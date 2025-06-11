package com.example.weatec.features.incidents.presentation.adjust_score_dialog

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.data.ScoreAdjustmentFlag
import com.example.weatec.features.incidents.data.ScoreAdjustmentReason
import com.example.weatec.features.incidents.data.api.UpdateIncidentScoreRequest
import com.example.weatec.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.example.weatec.features.incidents.domain.use_case.GetScoreAdjustmentFlagsUseCase
import com.example.weatec.features.incidents.domain.use_case.GetScoreAdjustmentReasonsUseCase
import com.example.weatec.features.incidents.domain.use_case.UpdateIncidentScoreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject


@HiltViewModel
class AdjustScoreViewModel @Inject constructor(
    private val getIncidentsStatusUseCase: GetIncidentsStatusUseCase,
    private val getScoreAdjustmentFlagsUseCase: GetScoreAdjustmentFlagsUseCase,
    private val getScoreAdjustmentReasonsUseCase: GetScoreAdjustmentReasonsUseCase,
    private val updateIncidentScoreUseCase: UpdateIncidentScoreUseCase
) : ViewModel() {

    private var _dataState = MutableStateFlow(AdjustScoreState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()

    val validateForm = mutableStateOf(false)
    var newScore = mutableStateOf("")
    var explanationText = mutableStateOf("")
    var selectedScoreAdjustmentFlag = mutableStateOf<ScoreAdjustmentFlag?>(null)
    var selectedScoreAdjustmentReason = mutableStateOf<ScoreAdjustmentReason?>(null)
    var status = mutableStateOf<IncidentStatus>(IncidentStatus())


    init {
        viewModelScope.launch {
            getStatuses()
            getReasons()
            getFlags()
        }
    }

    private fun getStatuses() {
        viewModelScope.launch {
            setStatusesState(DataState.Loading, emptyList())
            getIncidentsStatusUseCase.invoke().onSuccess {
                status.value = it.first {
                    it.refStatusCd?.contains(
                        "WMRC"
                    ) == true
                }
                setStatusesState(DataState.Success, it)
            }.onFailure {
                setStatusesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setStatusesState(state: DataState, data: List<IncidentStatus>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(statusesState = state, statusesList = data)
            }
        }
    }

    private fun getReasons() {
        viewModelScope.launch {
            setReasonsState(DataState.Loading, emptyList())
            getScoreAdjustmentReasonsUseCase.invoke().onSuccess {
                setReasonsState(DataState.Success, it)
            }.onFailure {
                setReasonsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setReasonsState(state: DataState, data: List<ScoreAdjustmentReason>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(adjustmentReasonState = state, scoreAdjustmentReasonList = data)
            }
        }
    }

    private fun getFlags() {
        viewModelScope.launch {
            setFlagsState(DataState.Loading, emptyList())
            getScoreAdjustmentFlagsUseCase.invoke().onSuccess {
                setFlagsState(DataState.Success, it)
            }.onFailure {
                setFlagsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setFlagsState(state: DataState, data: List<ScoreAdjustmentFlag>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(scoreAdjustmentState = state, scoreAdjustmentList = data)
            }
        }
    }

    fun validateForm(): Boolean {
        validateForm.value = true
        if (newScore.value.isEmpty() || explanationText.value.isEmpty()) {
            return false
        }
        validateForm.value = false
        return true
    }

    fun updateScore(incidentId: Int) {
        viewModelScope.launch {
            setUpdateScoreState(DataState.Loading)
            updateIncidentScoreUseCase.invoke(
                UpdateIncidentScoreRequest(
                    id = incidentId,
                    flag = selectedScoreAdjustmentFlag.value?.flagScoreNr,
                    reason = selectedScoreAdjustmentReason.value?.reasonName,
                    comment = explanationText.value,
                    scoreAdjustNr = newScore.value.toDouble(),
                    status = status.value.refStatusCd ?: "",
                )
            ).onSuccess {
                newScore.value = ""
                explanationText.value = ""
                selectedScoreAdjustmentFlag.value = null
                selectedScoreAdjustmentReason.value = null
                setUpdateScoreState(DataState.Success)
            }.onFailure {
                setUpdateScoreState(DataState.Error(it.message ?: ""))
            }
        }
    }

    private suspend fun setUpdateScoreState(state: DataState) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(updateScoreState = state)
            }
        }
    }

}

data class AdjustScoreState(

    val scoreAdjustmentState: DataState = DataState.Loading,
    val scoreAdjustmentList: List<ScoreAdjustmentFlag> = emptyList(),

    val adjustmentReasonState: DataState = DataState.Loading,
    val scoreAdjustmentReasonList: List<ScoreAdjustmentReason> = emptyList(),

    val statusesState: DataState = DataState.Loading,
    val statusesList: List<IncidentStatus> = emptyList(),

    val updateScoreState: DataState = DataState.Idle,
)