package com.weatec.weatecportalv3.features.apps.presentation.unacceptable_incident_setting

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.incidents.data.Incident
import com.weatec.weatecportalv3.features.incidents.data.IncidentStatus
import com.weatec.weatecportalv3.features.settings.data.RefLevel
import com.weatec.weatecportalv3.features.settings.data.UnacceptableIncidentSetting
import com.weatec.weatecportalv3.features.incidents.domain.use_case.GetIncidentsStatusUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetRefLevelsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetUnacceptableIncidentSettingUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateUnacceptableIncidentSettingUseCase
import com.google.gson.Gson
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
import kotlin.jvm.java

@HiltViewModel
class UnacceptableIncidentSettingViewModel @Inject constructor(
    private val getIncidentsStatusUseCase: GetIncidentsStatusUseCase,
    private val getRefLevelsUseCase: GetRefLevelsUseCase,
    private val getUnacceptableIncidentSettingUseCase: GetUnacceptableIncidentSettingUseCase,
    private val updateUnacceptableIncidentSettingUseCase: UpdateUnacceptableIncidentSettingUseCase
) : ViewModel() {

    private val dataStateMutex = Mutex()

    private var _filtersState = MutableStateFlow(DataState())
    val dataState = _filtersState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var name = mutableStateOf<String>("")
    var description = mutableStateOf<String>("")
    var status = mutableStateOf<IncidentStatus?>(null)
    var level = mutableStateOf<RefLevel?>(null)
    var score = mutableStateOf<String>("")

    private var settings: UnacceptableIncidentSetting? = null
    private var incident: Incident? = null

    init {
        getSettings()
    }

    private fun populate() {
        if (settings?.value != null) {
            val gson = Gson()
            incident = gson.fromJson(settings?.value, Incident::class.java)
            name.value = incident?.name ?: ""
            description.value = incident?.description ?: ""
            score.value = incident?.score ?: ""
            status.value =
                dataState.value.statusesList.firstOrNull { it.description == incident?.status }
            level.value =
                dataState.value.levelsList.firstOrNull { it.levelDisplayCd == incident?.refLevelCd }
        }
    }

    private fun getSettings() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getUnacceptableIncidentSettingUseCase.invoke().onSuccess {
                settings = it
                getStatuses()
                getLevels()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    private fun getLevels() {
        viewModelScope.launch {
            setLevelsState(DataState.Loading, emptyList())
            getRefLevelsUseCase.invoke().onSuccess {
                setLevelsState(DataState.Success, it)
                populate()
            }.onFailure {
                setLevelsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setLevelsState(state: DataState, data: List<RefLevel>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(levelsState = state, levelsList = data)
            }
        }
    }

    private fun getStatuses() {
        viewModelScope.launch {
            setStatusesState(DataState.Loading, emptyList())
            getIncidentsStatusUseCase.invoke().onSuccess {
                setStatusesState(DataState.Success, it)
                populate()
            }.onFailure {
                setStatusesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setStatusesState(state: DataState, data: List<IncidentStatus>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(statusesState = state, statusesList = data)
            }
        }
    }

    fun onSave() {
        if (settings != null) {
            val gson = Gson()
            val json = gson.toJson(
                incident?.copy(
                    name = name.value,
                    _description = description.value,
                    _score = score.value,
                    status = status.value?.description,
                    refLevelCd = level.value?.levelDisplayCd
                )
            )
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateUnacceptableIncidentSettingUseCase.invoke(
                    settings!!.copy(
                        value = json
                    )
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Settings updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

}

data class DataState(

    val statusesState: DataState = DataState.Loading,
    val statusesList: List<IncidentStatus> = emptyList(),

    val levelsState: DataState = DataState.Loading,
    val levelsList: List<RefLevel> = emptyList()
)