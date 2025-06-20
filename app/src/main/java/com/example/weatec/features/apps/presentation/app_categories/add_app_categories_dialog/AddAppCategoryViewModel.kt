package com.example.weatec.features.apps.presentation.app_categories.add_app_categories_dialog

import android.R.attr.name
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.api.CreateAppCategoryRequest
import com.example.weatec.features.apps.data.api.CreateAppGroupRequest
import com.example.weatec.features.apps.domain.usecase.CreateAppCategoryUseCase
import com.example.weatec.features.apps.domain.usecase.CreateAppGroupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AddAppCategoryViewModel @Inject constructor(
    val createAppCategoryUseCase: CreateAppCategoryUseCase
) : ViewModel() {

    var showLoader = mutableStateOf(false)

    var categoryName = mutableStateOf<String>("")
    var categoryType = mutableStateOf<String?>(null)
    var categoryLevel = mutableStateOf<AppCategoryLevel?>(null)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun createNewAppCategory() {

        if (
            categoryName.value.isEmpty() ||
            categoryType.value == null ||
            categoryLevel.value == null
        ) {
            return
        }

        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            createAppCategoryUseCase.invoke(
                CreateAppCategoryRequest(
                    name = categoryName.value,
                    level = categoryLevel.value?.categoryLevelCD,
                    type = categoryType.value
                )
            ).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}