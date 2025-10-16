package com.weatec.weatecportalv3.features.settings.presentation.system_settings.edit_setting

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.settings.data.ModuleSetting
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetSettingDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateSettingDetailsUseCase
import com.weatec.weatecportalv3.features.settings.navigation.EditSettingDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditSettingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getSettingDetailsUseCase: GetSettingDetailsUseCase,
    private val updateSettingDetailsUseCase: UpdateSettingDetailsUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var module = mutableStateOf<String?>(null)
    var type = mutableStateOf<String?>(null)
    var name = mutableStateOf<String>("")
    var description = mutableStateOf<String>("")
    var value = mutableStateOf<String>("")

    private var settings: ModuleSetting? = null

    init {
        val settingId: Int = savedStateHandle.toRoute<EditSettingDetails>().settingId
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
            getSettingDetailsUseCase.invoke(id).onSuccess {
                settings = it
                populate()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave() {
        if (settings != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateSettingDetailsUseCase.invoke(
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