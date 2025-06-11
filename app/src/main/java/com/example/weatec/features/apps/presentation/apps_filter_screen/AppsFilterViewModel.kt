package com.example.weatec.features.apps.presentation.apps_filter_screen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.features.apps.data.AppsListFilters
import com.example.weatec.core.data.StateData
import com.example.weatec.features.apps.data.AppPlatform
import com.example.weatec.features.contacts.presentation.contacts_filter_screen.ContactsFilterState
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppsFilterViewModel @Inject constructor(
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {

    private var _filtersState = MutableStateFlow(AppsFilterState())
    val filtersState = _filtersState.asStateFlow()

    var appName = mutableStateOf<String?>(null)
    var appID = mutableStateOf<String?>(null)
    var packageName = mutableStateOf<String?>(null)
    var platform = mutableStateOf<AppPlatform?>(null)
    var otherDeviceCategoryName = mutableStateOf<String?>(null)
    var otherDeviceScoreLevel = mutableStateOf<String?>(null)
    var phoneCategoryName = mutableStateOf<String?>(null)
    var phoneScoreLevel = mutableStateOf<String?>(null)


    init {
        getStatesList()
    }

    fun populateFilters(filters: AppsListFilters) {
        appName.value = filters.appName
        appID.value = filters.appID
        packageName.value = filters.packageName
        platform.value = filters.platform
        otherDeviceCategoryName.value = filters.otherDeviceCategoryName
        otherDeviceScoreLevel.value = filters.otherDeviceScoreLevel
        phoneCategoryName.value = filters.phoneCategoryName
        phoneScoreLevel.value = filters.phoneScoreLevel
    }

    fun onSave(): AppsListFilters? {
        return AppsListFilters(
            appName.value,
            appID.value,
            packageName.value,
            platform.value,
            otherDeviceCategoryName.value,
            otherDeviceScoreLevel.value,
            phoneCategoryName.value,
            phoneScoreLevel.value,
        )
    }

    private fun getStatesList() {
        viewModelScope.launch {
//            getAllStatesUseCase.invoke().onSuccess {
//                setRolesState(DataState.Success, it)
//            }.onFailure {
//                setRolesState(DataState.Error(it.message ?: ""), emptyList())
//            }
        }
    }

    private fun setRolesState(state: DataState, data: List<AppPlatform>) {
        _filtersState.update {
            it.copy(platformsState = state, platformsList = data)
        }
    }

}

data class AppsFilterState(

    val platformsState: DataState = DataState.Loading,
    val platformsList: List<AppPlatform> = emptyList(),
)