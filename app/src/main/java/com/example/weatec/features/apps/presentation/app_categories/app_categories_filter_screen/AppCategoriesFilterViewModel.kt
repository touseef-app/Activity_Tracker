package com.example.weatec.features.apps.presentation.app_categories.app_categories_filter_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.apps.data.AppCategoriesFilters
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.domain.usecase.GetCategoryLevelsUseCase
import com.example.weatec.features.apps.domain.usecase.GetCategoryTypesUseCase
import com.example.weatec.features.apps.presentation.apps_filter_screen.AppsFilterState
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.features.devices.domain.use_case.GetDevicePlatformsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AppCategoriesFilterViewModel @Inject constructor(
) : ViewModel() {

    var categoryName = mutableStateOf<String?>(null)
    var categoryID = mutableStateOf<String?>(null)
    var categoryType = mutableStateOf<String?>(null)
    var categoryLevel = mutableStateOf<AppCategoryLevel?>(null)

    fun populateFilters(filters: AppCategoriesFilters) {
        categoryName.value = filters.categoryName
        categoryID.value = filters.categoryID
        categoryLevel.value = filters.categoryLevel
        categoryType.value = filters.categoryType
    }

    fun onSave(): AppCategoriesFilters? {
        return AppCategoriesFilters(
            categoryName.value,
            categoryID.value,
            categoryType.value,
            categoryLevel.value,
        )
    }

}