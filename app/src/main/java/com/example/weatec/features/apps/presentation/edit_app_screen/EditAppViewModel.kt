package com.example.weatec.features.apps.presentation.edit_app_screen

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.weatec.core.data.DataState
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.data.UiEvent
import com.example.weatec.features.apps.data.App
import com.example.weatec.features.apps.data.AppCategoryLevel
import com.example.weatec.features.apps.data.AppDeviceCategory
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.domain.usecase.GetAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppInstallerSourcesUseCase
import com.example.weatec.features.apps.domain.usecase.GetSameCategoryAppsUseCase
import com.example.weatec.features.apps.navigation.EditApp
import com.example.weatec.features.usage_record.data.api.GetEventsCountRequest
import com.example.weatec.features.usage_record.domain.use_case.GetEventsCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditAppViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    val getAppDetailsUseCase: GetAppDetailsUseCase,
    val getAppInstallerSourcesUseCase: GetAppInstallerSourcesUseCase,
    val getEventsCountUseCase: GetEventsCountUseCase,
    val getSameCategoryAppsUseCase: GetSameCategoryAppsUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(DataState())
    val dataState = _dataState.asStateFlow()

//    private var _app = mutableStateOf<App>(App())
//    val appInfo = _app

    var selectedAppGroup = mutableStateOf<AppGroup?>(null)

    var otherDevicesState = mutableStateOf<DeviceState?>(DeviceState())
    var otherMDMState =
        mutableStateOf<DeviceState?>(DeviceState(selectedCategory = DeviceCategoryState.Private))
    var phonesState = mutableStateOf<DeviceState?>(DeviceState())
    var phonesMDMState =
        mutableStateOf<DeviceState?>(DeviceState(selectedCategory = DeviceCategoryState.Private))

    var enableOtherMDMTraffic = mutableStateOf(true)
    var enablePhonesTraffic = mutableStateOf(false)
    var enablePhonesMDMTraffic = mutableStateOf(false)

    var reviewerNotes = mutableStateOf("")

    var selectedInstallerSources = mutableStateListOf<InstallerSource>()
    var installerSourcesList: List<InstallerSource> = emptyList()
    val tempInstallerSourcesList: SnapshotStateList<InstallerSource> = mutableStateListOf()

    var selectedSameCategoryApps = mutableStateListOf<App>()

    fun updateDataSelection(commonDataState: CommonDataState) {
        selectedAppGroup.value =
            commonDataState.appGroupsList.firstOrNull { it.id == _dataState.value.appInfo.appGroupId }
        installerSourcesList = commonDataState.installerSourcesList
        updateTempInstallerSourcesList()
    }

    fun updateTempInstallerSourcesList() {
        tempInstallerSourcesList.clear()
        tempInstallerSourcesList.addAll(installerSourcesList.filterNot {
            selectedInstallerSources.contains(
                it
            )
        })
    }

    init {
        val details: EditApp
        if (savedStateHandle.get<EditApp>("route") != null) {
            details = savedStateHandle.get<EditApp>("route") ?: EditApp(id = 0)
        } else {
            details = savedStateHandle.toRoute<EditApp>()
        }
        getDetails(details.id)
        getAppInstallerSourcesList(details.id)
        getSameCategoryApps(details.id)
    }

    fun updateOtherDeviceState(deviceState: DeviceState?) {
        otherDevicesState.value = deviceState
        if (enableOtherMDMTraffic.value == false) {
            otherMDMState.value = deviceState
        }
        if (enablePhonesTraffic.value == false) {
            phonesState.value = deviceState
        }
        if (enablePhonesMDMTraffic.value == false) {
            phonesMDMState.value = deviceState
        }
    }

    fun updatePhoneState(deviceState: DeviceState?) {
        phonesState.value = deviceState
    }

    fun updateOtherMDMState(deviceState: DeviceState?) {
        otherMDMState.value = deviceState
        if (enablePhonesMDMTraffic.value == false) {
            phonesMDMState.value = deviceState
        }
    }

    fun updatePhonesMDMState(deviceState: DeviceState?) {
        phonesMDMState.value = deviceState
    }

    fun enableDisablePhonesTraffic(enable: Boolean) {
        enablePhonesTraffic.value = enable
        if (!enable) {
            phonesState.value = otherDevicesState.value
        }
    }

    fun enableDisablePhonesMDMTraffic(enable: Boolean) {
        enablePhonesMDMTraffic.value = enable
        if (!enable) {
            phonesMDMState.value = otherMDMState.value
        }
    }

    fun enableDisableOtherMDMTraffic(enable: Boolean) {
        enableOtherMDMTraffic.value = enable
        if (!enable) {
            otherMDMState.value = otherDevicesState.value
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppDetailsUseCase.invoke(id).onSuccess {
                setAppDetailsState(it)
                it.categorization?.let {
//                    if (it.sameScoring == true && it.sameScoringMDM == null && it.sameScoringOtherMDM == null) {
                    enableOtherMDMTraffic.value = it.sameScoringOtherMDM == false
                    enablePhonesTraffic.value = it.sameScoring == false
                    enablePhonesMDMTraffic.value = it.sameScoringMDM == false
//                    }

                    it.otherMdmDevice?.let {
                        phonesMDMState.value = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                    }

                    it.mdmDevice?.let {
                        val state = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                        updateOtherMDMState(state)
                    }

                    it.phone?.let {
                        phonesState.value = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                    }

                    it.otherDevice?.let {
                        val state = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                        updateOtherDeviceState(state)
                    }
                }
                getEventsCount(1)
                getEventsCount(2)
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    private fun setAppDetailsState(data: App) {
        _dataState.update {
            it.copy(appInfo = data)
        }
    }

    private fun getAppDeviceCategoryState(info: AppDeviceCategory): DeviceCategoryState? {
        return when (info.appTypeName) {
            DeviceCategoryState.Private.label -> DeviceCategoryState.Private

            "PrivateUnless", DeviceCategoryState.PrivateUnless.label -> {
                DeviceCategoryState.PrivateUnless
            }

            "Monitored", DeviceCategoryState.Monitored.label -> {
                DeviceCategoryState.Monitored
            }

            DeviceCategoryState.Unacceptable.label -> DeviceCategoryState.Unacceptable

            else -> null
        }
    }

    fun getAppInstallerSourcesList(id: Int) {
        viewModelScope.launch {
            getAppInstallerSourcesUseCase.invoke(id).onSuccess { result ->
                selectedInstallerSources.clear()
                selectedInstallerSources.addAll(result)
                setAppInstallerSourcesState(result)
                updateTempInstallerSourcesList()
            }.onFailure { error ->
                setAppInstallerSourcesState(emptyList())
            }
        }
    }

    private fun setAppInstallerSourcesState(data: List<InstallerSource>) {
        _dataState.update {
            it.copy(appInstallerSourcesList = data)
        }
    }

    fun getEventsCount(categoryId: Int) {
        viewModelScope.launch {
            getEventsCountUseCase.invoke(
                GetEventsCountRequest(
                    categoryTypeNr = categoryId,
                    appPackageName = _dataState.value.appInfo.appPackageName ?: "",
                    appPlatform = _dataState.value.appInfo.appPlatform ?: "",
                )
            ).onSuccess { result ->
                if (categoryId == 2) setPhoneEventsCountState(result) else setOtherDeviceEventsCountState(
                    result
                )
            }.onFailure { error ->
                setPhoneEventsCountState(0)
            }
        }
    }

    private fun setPhoneEventsCountState(data: Int) {
        _dataState.update {
            it.copy(phoneEventsCount = data)
        }
    }

    private fun setOtherDeviceEventsCountState(data: Int) {
        _dataState.update {
            it.copy(otherDeviceEventsCount = data)
        }
    }

    private fun getSameCategoryApps(id: Int) {
        viewModelScope.launch {
            getSameCategoryAppsUseCase.invoke(id).onSuccess { result ->
                val state = if (result.isEmpty()) DataState.NoDataFound else DataState.Success
                setSameCategoryAppsState(state, result)
            }.onFailure { error ->
                setSameCategoryAppsState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setSameCategoryAppsState(state: DataState, data: List<App>) {
        _dataState.update {
            it.copy(sameCategoryAppsListState = state, sameCategoryAppsList = data)
        }
    }
}

data class DataState(

    val appInfo: App = App(),

    val appInstallerSourcesList: List<InstallerSource> = emptyList(),

    val phoneEventsCount: Int = 0,
    val otherDeviceEventsCount: Int = 0,

    val sameCategoryAppsListState: DataState = DataState.Loading,
    val sameCategoryAppsList: List<App> = listOf(
        App(
            id = 0,
            appName = "System UI",
            appPackageName = "com.abc",
            appPlatform = "google"
        ),
        App(
            id = 1,
            appName = "System UI",
            appPackageName = "com.abc",
            appPlatform = "google"
        ),
        App(
            id = 2,
            appName = "System UI",
            appPackageName = "com.abc",
            appPlatform = "google"
        )
    )//emptyList()

)

data class DeviceState(
    val selectedGuideline: AppGuidelineCategory? = null,
    val selectedCategory: DeviceCategoryState? = null,
    val selectedCategoryLevel: AppCategoryLevel? = null,
    val manualScore: String? = null
)

sealed class DeviceCategoryState(val label: String) {
    object Private : DeviceCategoryState("Private")
    object PrivateUnless : DeviceCategoryState("Private Unless")
    object Monitored : DeviceCategoryState("Monitored")
    object Unacceptable : DeviceCategoryState("Unacceptable")
}