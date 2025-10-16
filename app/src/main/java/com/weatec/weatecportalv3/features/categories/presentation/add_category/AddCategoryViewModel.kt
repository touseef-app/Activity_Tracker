package com.weatec.weatecportalv3.features.categories.presentation.add_category

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.core.data.UiEvent
import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.features.categories.data.CategoryType
import com.weatec.weatecportalv3.features.categories.domain.use_case.AddCategoryUseCase
import com.weatec.weatecportalv3.features.categories.domain.use_case.UpdateCategoryUseCase
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddCategoryViewModel @Inject constructor(
    private val addCategoryUseCase: AddCategoryUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val showLoader = mutableStateOf(false)

    val validateForm = mutableStateOf(false)

    val sourceId = mutableStateOf<String?>(null)
    val topLevelName = mutableStateOf<String?>(null)
    val name = mutableStateOf<String?>(null)
    val description = mutableStateOf<String?>(null)
    val type = mutableStateOf<CategoryType?>(null)
    val level = mutableStateOf<RefCategoryLevel?>(null)

    fun populateType(category: Category, types: List<CategoryType>,){
        type.value = types.firstOrNull { type -> type.categoryTypeCd == category.categoryType }
    }

    fun populateLevel(category: Category, levels: List<RefCategoryLevel>){
        level.value = levels.firstOrNull { level -> level.categoryLevelCD == category.level }
    }

    fun populate(category: Category, types: List<CategoryType>, levels: List<RefCategoryLevel>){
        sourceId.value = category.sourceCategoryId.toString()
        topLevelName.value = category.topLevelName ?: ""
        name.value = category.name ?: ""
        description.value = category.description ?: ""
        type.value = types.firstOrNull { type -> type.categoryTypeCd == category.categoryType }
        level.value = levels.firstOrNull { level -> level.categoryLevelCD == category.level }
    }

    fun addCategory() {
        if (!validateForm()){
            return
        }
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            addCategoryUseCase.invoke(
                request = Category(
                    sourceCategoryId = sourceId.value?.toInt(),
                    topLevelName = topLevelName.value,
                    name = name.value,
                    description = description.value,
                    categoryType = type.value?.categoryTypeCd,
                    level = level.value?.categoryLevelCD,
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(it))
            }.onFailure {

                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }

    fun updateCategory(category: Category) {
        if (!validateForm()){
            return
        }
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateCategoryUseCase.invoke(
                request = Category(
                    categoryId = category.categoryId,
                    activeYn = category.activeYn,
                    method = "put",
                    sourceCategoryId = sourceId.value?.toInt(),
                    topLevelName = topLevelName.value,
                    name = name.value,
                    description = description.value,
                    categoryType = type.value?.categoryTypeCd,
                    level = level.value?.categoryLevelCD,
                )
            ).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage(it))
            }.onFailure {

                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: ""))
            }
        }
    }

    fun validateForm(): Boolean{
        validateForm.value = true

        return ( name.value != null && type.value != null && level.value != null )
    }


}
