package com.example.weatec.features.apps.presentation.new_app_notification_email_setting

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.apps.navigation.NewAppSetting
import com.example.weatec.features.settings.data.NewAppEmailSetting
import com.example.weatec.features.settings.domain.usecase.GetModulesUseCase
import com.example.weatec.features.settings.domain.usecase.GetNewAppEmailSettingUseCase
import com.example.weatec.features.settings.domain.usecase.GetTypesUseCase
import com.example.weatec.features.settings.domain.usecase.UpdateNewAppEmailSettingUseCase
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
class NewAppEmailSettingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getModulesUseCase: GetModulesUseCase,
    private val getTypesUseCase: GetTypesUseCase,
    private val getNewAppEmailSettingUseCase: GetNewAppEmailSettingUseCase,
    private val updateNewAppEmailSettingUseCase: UpdateNewAppEmailSettingUseCase
) : ViewModel() {

    private val dataStateMutex = Mutex()

    private var _filtersState = MutableStateFlow(DataState())
    val dataState = _filtersState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var module = mutableStateOf<String?>(null)
    var type = mutableStateOf<String?>(null)
    var name = mutableStateOf<String>("")
    var description = mutableStateOf<String>("")
    var value = mutableStateOf<String>("")

    private var settings: NewAppEmailSetting? = null

    init {
        val settingId: Int = savedStateHandle.toRoute<NewAppSetting>().settingId
        getSettings(settingId)
    }

    private fun populate() {
        if (settings != null) {
            name.value = settings?.name ?: ""
            module.value = settings?.module ?: ""
            type.value = settings?.type ?: ""
            description.value = settings?.description ?: ""
            value.value = settings?.value ?: ""
        }
    }

    private fun getSettings(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getNewAppEmailSettingUseCase.invoke(id).onSuccess {
                settings = it
                populate()
                getModules()
                getTypes()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    private fun getTypes() {
        viewModelScope.launch {
            setTypesState(DataState.Loading, emptyList())
            getTypesUseCase.invoke().onSuccess {
                setTypesState(DataState.Success, it)
            }.onFailure {
                setTypesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setTypesState(state: DataState, data: List<String>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(typesState = state, typesList = data)
            }
        }
    }

    private fun getModules() {
        viewModelScope.launch {
            setModulesState(DataState.Loading, emptyList())
            getModulesUseCase.invoke().onSuccess {
                setModulesState(DataState.Success, it)
            }.onFailure {
                setModulesState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private suspend fun setModulesState(state: DataState, data: List<String>) {
        dataStateMutex.withLock {
            _filtersState.update {
                it.copy(modulesState = state, modulesList = data)
            }
        }
    }

    fun onSave() {
        if (settings != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateNewAppEmailSettingUseCase.invoke(
                    settings!!.copy(
                        name = name.value,
                        module = module.value,
                        type = type.value,
                        description = description.value,
                        value = value.value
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

    val modulesState: DataState = DataState.Loading,
    val modulesList: List<String> = emptyList(),

    val typesState: DataState = DataState.Loading,
    val typesList: List<String> = emptyList()
)