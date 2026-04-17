package com.weatec.weatecportalv3.features.incidents.presentation.adjust_score_dialog

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.incidents.data.GuidelineCategory
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentFlag
import com.weatec.weatecportalv3.features.settings.data.ScoreAdjustmentReason
import com.weatec.weatecportalv3.features.incidents.data.api.RuleAndScoreAdjustmentRequest
import com.weatec.weatecportalv3.features.incidents.data.api.UpdateIncidentScoreRequest
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetGuidelineCategoriesUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetScoreAdjustmentFlagsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetScoreAdjustmentReasonsUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.RequestRuleAndScoreAdjustmentUseCase
import com.weatec.weatecportalv3.features.incidents.domain.use_case.UpdateIncidentScoreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject


@HiltViewModel
class AdjustScoreViewModel @Inject constructor(
    private val requestRuleAndScoreAdjustmentUseCase: RequestRuleAndScoreAdjustmentUseCase,
    private val getGuidelineCategoriesUseCase: GetGuidelineCategoriesUseCase,
    private val getIncidentsStatusUseCase: GetIncidentsStatusUseCase,
    private val getScoreAdjustmentFlagsUseCase: GetScoreAdjustmentFlagsUseCase,
    private val getScoreAdjustmentReasonsUseCase: GetScoreAdjustmentReasonsUseCase,
    private val updateIncidentScoreUseCase: UpdateIncidentScoreUseCase,
) : ViewModel() {

    private var _dataState = MutableStateFlow(AdjustScoreState())
    val dataState = _dataState.asStateFlow()
    private val dataStateMutex = Mutex()

    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)
    var newScore = mutableStateOf("")
    var explanationText = mutableStateOf("")
    var selectedScoreAdjustmentFlag = mutableStateOf<ScoreAdjustmentFlag?>(null)
    var selectedScoreAdjustmentReason = mutableStateOf<ScoreAdjustmentReason?>(null)
    var status = mutableStateOf<IncidentStatus>(IncidentStatus())
    var selectedGuideLineCategory = mutableStateOf<GuidelineCategory?>(null)


    init {
        viewModelScope.launch {
            getGuidelineCategories()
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

    private fun getGuidelineCategories() {
        viewModelScope.launch {
            setGuidelineCategoriesState(DataState.Loading, emptyList())
            getGuidelineCategoriesUseCase.invoke().onSuccess {
                setGuidelineCategoriesState(DataState.Success, it)
            }.onFailure {
                setGuidelineCategoriesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setGuidelineCategoriesState(state: DataState, data: List<GuidelineCategory>) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(guidelineCategoryState = state, guidelineCategoriesList = data)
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

    fun validateRuleAdjRequest(): Boolean {
        validateForm.value = true
        if (selectedScoreAdjustmentFlag.value == null) {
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

    suspend fun setUpdateScoreState(state: DataState) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(updateScoreState = state)
            }
        }
    }

    fun adjustUnreviewedRuleAndScore(incidentId: Int, adjustOnlyRule: Boolean, deviceId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            setUnreviewedRuleAndScoreAdjState(DataState.Loading)
            requestRuleAndScoreAdjustmentUseCase.invoke(
                RuleAndScoreAdjustmentRequest(
                    incidentId = incidentId,
                    adjustScoreNr = newScore.value,
                    comment = explanationText.value,
                    reason = if (adjustOnlyRule) "NeedsRuleAdjustment" else selectedScoreAdjustmentReason.value?.reasonName,
                    status = if (adjustOnlyRule) null else "OPEN",
                    guidelinesCategory = if (adjustOnlyRule) null else "${selectedGuideLineCategory.value?.name}:${selectedGuideLineCategory.value?.categoryId}",
                    flag = if (adjustOnlyRule) null else selectedScoreAdjustmentFlag.value?.flagScoreNr,
                    deviceId = deviceId
                )
            ).onSuccess {
                newScore.value = ""
                explanationText.value = ""
                selectedScoreAdjustmentFlag.value = null
                selectedScoreAdjustmentReason.value = null
                selectedGuideLineCategory.value = null
                setUnreviewedRuleAndScoreAdjState(DataState.SuccessWithMessage(it))
            }.onFailure {
                setUnreviewedRuleAndScoreAdjState(DataState.Error(it.message ?: ""))
            }
        }
    }

    suspend fun setUnreviewedRuleAndScoreAdjState(state: DataState) {
        dataStateMutex.withLock {
            _dataState.update {
                it.copy(unreviewedRuleAndScoreAdjState = state)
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

    val guidelineCategoryState: DataState = DataState.Loading,
    val guidelineCategoriesList: List<GuidelineCategory> = emptyList(),

    val updateScoreState: DataState = DataState.Idle,

    val unreviewedRuleAndScoreAdjState: DataState = DataState.Idle,
)