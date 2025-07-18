package com.example.weatec.features.settings.presentation.ref_levels.edit_ref_level

import android.R.attr.description
import android.R.attr.name
import android.R.attr.type
import android.R.attr.value
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.settings.data.RefLevel
import com.example.weatec.features.settings.data.ModuleSetting
import com.example.weatec.features.settings.domain.usecase.GetRefLevelDetailsUseCase
import com.example.weatec.features.settings.domain.usecase.GetSettingDetailsUseCase
import com.example.weatec.features.settings.domain.usecase.UpdateRefLevelDetailsUseCase
import com.example.weatec.features.settings.domain.usecase.UpdateSettingDetailsUseCase
import com.example.weatec.features.settings.navigation.EditRefLevelDetails
import com.example.weatec.features.settings.navigation.EditSettingDetails
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditRefLevelViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRefLevelDetailsUseCase: GetRefLevelDetailsUseCase,
    private val updateRefLevelDetailsUseCase: UpdateRefLevelDetailsUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var levelDisplayCd = mutableStateOf<String?>(null)
    var startValue = mutableStateOf<String?>(null)
    var endValue = mutableStateOf<String?>("")
    var createIncidentYN = mutableStateOf<String?>(null)
    var flagURL = mutableStateOf<String?>(null)

    private var refLevel: RefLevel? = null

    init {
        val refLevelCd: String = savedStateHandle.toRoute<EditRefLevelDetails>().refLevelCd
        getRefLevel(refLevelCd)
    }

    private fun populate() {
        if (refLevel != null) {
            levelDisplayCd.value = refLevel?.levelDisplayCd ?: ""
            startValue.value = refLevel?.startValue ?: ""
            endValue.value = refLevel?.endValue ?: ""
            createIncidentYN.value = refLevel?.createIncidentYN ?: ""
            flagURL.value = refLevel?.levelFlag ?: ""
        }
    }

    private fun getRefLevel(level: String) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getRefLevelDetailsUseCase.invoke(level).onSuccess {
                refLevel = it
                populate()
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }

    fun onSave() {
        if (refLevel != null) {
            viewModelScope.launch {
                _uiEvent.emit(DefaultUiEvent.Loading)
                updateRefLevelDetailsUseCase.invoke(
                    refLevel!!.copy(
                        levelDisplayCd = levelDisplayCd.value,
                        startValue = startValue.value,
                        endValue = endValue.value,
                        createIncidentYN = createIncidentYN.value,
                        levelFlag = flagURL.value
                    )
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Ref Level updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

}