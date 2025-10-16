package com.weatec.weatecportalv3.features.apps.presentation.app_categories.app_categories_filter_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.weatec.weatecportalv3.features.apps.data.AppCategoriesFilters
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class AppCategoriesFilterViewModel @Inject constructor(
) : ViewModel() {

    var categoryName = mutableStateOf<String?>(null)
    var categoryID = mutableStateOf<String?>(null)
    var categoryType = mutableStateOf<String?>(null)
    var categoryLevel = mutableStateOf<RefCategoryLevel?>(null)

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