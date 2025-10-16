package com.weatec.weatecportalv3.features.settings.presentation.ref_category_levels.edit_ref_category_level

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetRefCategoryLevelDetailsUseCase
import com.weatec.weatecportalv3.features.settings.domain.usecase.UpdateRefCategoryLevelDetailsUseCase
import com.weatec.weatecportalv3.features.settings.navigation.EditRefCategoryLevelDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditRefCategoryLevelViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRefCategoryLevelDetailsUseCase: GetRefCategoryLevelDetailsUseCase,
    private val updateRefCategoryLevelDetailsUseCase: UpdateRefCategoryLevelDetailsUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)
    val validateForm = mutableStateOf(false)

    var categoryLevelCD = mutableStateOf<String?>(null)
    var pointNr = mutableStateOf<String?>(null)

    private var refLevel: RefCategoryLevel? = null

    init {
        val refLevelCd: String = savedStateHandle.toRoute<EditRefCategoryLevelDetails>().refCategoryLevelCd
        getRefLevel(refLevelCd)
    }

    private fun populate() {
        if (refLevel != null) {
            categoryLevelCD.value = refLevel?.categoryLevelCD ?: ""
            pointNr.value = "${refLevel?.pointNr}"
        }
    }

    private fun getRefLevel(level: String) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getRefCategoryLevelDetailsUseCase.invoke(level).onSuccess {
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
                updateRefCategoryLevelDetailsUseCase.invoke(
                    refLevel!!.copy(
                        categoryLevelCD = categoryLevelCD.value,
                        pointNr = pointNr.value?.toIntOrNull(),
                    )
                ).onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Ref Category Level updated successfully"))
                }.onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
                }
            }
        }
    }

}