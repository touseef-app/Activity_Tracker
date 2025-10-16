package com.weatec.weatecportalv3.features.apps.presentation.app_categories.add_app_categories_dialog

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.apps.data.api.CreateAppCategoryRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.CreateAppCategoryUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.UpdateAppGuidelineCategoryUseCase
import com.weatec.weatecportalv3.features.apps.navigation.ViewAndUpdateAppGuidelineCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject


@HiltViewModel
class AddAppCategoryViewModel @Inject constructor(
    val savedStateHandle: SavedStateHandle,
    private val createAppCategoryUseCase: CreateAppCategoryUseCase,
    private val updateAppGuidelineCategoryUseCase: UpdateAppGuidelineCategoryUseCase
) : ViewModel() {
//    private val updateAppGuidelineCategory: UpdateAppGuidelineCategory = savedStateHandle.toRoute<UpdateAppGuidelineCategory>()
//    private val appGuidelineCategory = Json.decodeFromString(AppGuidelineCategory.serializer(), updateAppGuidelineCategory.appGuideLine)

    private var appGuidelineCategory : AppGuidelineCategory? = null
    var showLoader = mutableStateOf(false)

    var categoryName = mutableStateOf<String>("")
    var categoryType = mutableStateOf<String?>(null)
    var categoryLevel = mutableStateOf<RefCategoryLevel?>(null)

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun populate(categoryLevelList: List<RefCategoryLevel>){
        val updateAppGuidelineCategory: ViewAndUpdateAppGuidelineCategory = savedStateHandle.toRoute<ViewAndUpdateAppGuidelineCategory>()
        appGuidelineCategory = Json.decodeFromString(AppGuidelineCategory.serializer(), updateAppGuidelineCategory.appGuideLine)


        categoryName.value = appGuidelineCategory?.name ?: ""
        categoryType.value = appGuidelineCategory?.categoryType
        categoryLevel.value = categoryLevelList.firstOrNull { cat -> cat.categoryLevelCD == appGuidelineCategory?.categoryLevelCD }

    }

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

    fun updateAppCategory() {

        if (
            categoryName.value.isEmpty() ||
            categoryType.value == null ||
            categoryLevel.value == null
        ) {
            return
        }

        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateAppGuidelineCategoryUseCase.invoke(
                AppGuidelineCategory(
                    id = appGuidelineCategory?.id,
                    activeYN = appGuidelineCategory?.activeYN,
                    name = categoryName.value,
                    categoryType = categoryType.value,
                    categoryLevelCD = categoryLevel.value?.categoryLevelCD,
                    categoryScoreNr = appGuidelineCategory?.categoryScoreNr,
                    method = "PUT"
                )
            ).onSuccess { result ->
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(result))
            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }
}