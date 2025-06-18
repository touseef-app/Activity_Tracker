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
import com.example.weatec.features.apps.data.AppDeviceCategory
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.CategoryLevel
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.domain.usecase.GetAppDetailsUseCase
import com.example.weatec.features.apps.navigation.EditApp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditAppViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle, val getAppDetailsUseCase: GetAppDetailsUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(DataState())
    val dataState = _dataState.asStateFlow()

    private var _app = mutableStateOf<App>(App())
    val appInfo = _app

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

    val tempInstallerSourcesList: SnapshotStateList<InstallerSource> = mutableStateListOf()

    var selectedSameCategoryApps = mutableStateListOf<App>()

    fun updateTempInstallerSourcesList() {
        tempInstallerSourcesList.clear()
        tempInstallerSourcesList.addAll(_dataState.value.installerSourcesList.filterNot {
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
                _app.value = it
                it.categorization?.let {
//                    if (it.sameScoring == true && it.sameScoringMDM == null && it.sameScoringOtherMDM == null) {
                    enableOtherMDMTraffic.value = it.sameScoringOtherMDM == true
                    enablePhonesTraffic.value = it.sameScoring == true
                    enablePhonesMDMTraffic.value = it.sameScoringMDM == true
//                    }
                    it.otherDevice?.let {
                        otherDevicesState.value = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = CategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                    }
                    it.phone?.let {
                        phonesState.value = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = CategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                    }
                    it.mdmDevice?.let {
                        otherMDMState.value = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = CategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                    }
                    it.otherMdmDevice?.let {
                        phonesMDMState.value = DeviceState(
                            selectedGuideline = AppGuidelineCategory(name = it.categoryName),
                            selectedCategory = getAppDeviceCategoryState(it),
                            selectedCategoryLevel = CategoryLevel(categoryLevelCD = it.categoryLevel),
                            manualScore = it.manualScoreNr
                        )
                    }
                }
                _uiEvent.emit(DefaultUiEvent.Success)
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
            }
        }
    }

    fun getAppDeviceCategoryState(info: AppDeviceCategory): DeviceCategoryState? {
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
}

data class DataState(

    val appGroupsState: DataState = DataState.Loading,
    val appGroupsList: List<AppGroup> = emptyList(),

    val guidelinesCategoriesState: DataState = DataState.Loading,
    val guidelinesCategoriesList: List<AppGuidelineCategory> = emptyList(),

    val categoryLevelsState: DataState = DataState.Loading,
    val categoryLevelsList: List<CategoryLevel> = emptyList(),

    val installerSourcesListState: DataState = DataState.Loading,
    val installerSourcesList: List<InstallerSource> = emptyList(),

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
    val selectedCategoryLevel: CategoryLevel? = null,
    val manualScore: String? = null
)

sealed class DeviceCategoryState(val label: String) {
    object Private : DeviceCategoryState("Private")
    object PrivateUnless : DeviceCategoryState("Private Unless")
    object Monitored : DeviceCategoryState("Monitored")
    object Unacceptable : DeviceCategoryState("Unacceptable")
}