package com.example.weatec.features.apps.presentation.edit_app_screen

import android.util.Log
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
import com.example.weatec.features.apps.data.AppGroup
import com.example.weatec.features.apps.data.AppGuidelineCategory
import com.example.weatec.features.apps.data.AppType
import com.example.weatec.features.apps.data.InstallerSource
import com.example.weatec.features.apps.domain.usecase.DeleteAppUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppDetailsUseCase
import com.example.weatec.features.apps.domain.usecase.GetAppInstallerSourcesUseCase
import com.example.weatec.features.apps.domain.usecase.GetSameCategoryAppsUseCase
import com.example.weatec.features.apps.domain.usecase.UpdateAppDetailsUseCase
import com.example.weatec.features.apps.navigation.EditApp
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.api.GetAppEventsRequest
import com.example.weatec.features.usage_record.data.api.GetEventsCountRequest
import com.example.weatec.features.usage_record.domain.use_case.GetAppEventsUseCase
import com.example.weatec.features.usage_record.domain.use_case.GetEventsCountUseCase
import com.google.gson.Gson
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
    val getSameCategoryAppsUseCase: GetSameCategoryAppsUseCase,
    val getAppEventsUseCase: GetAppEventsUseCase,
    val updateAppDetailsUseCase: UpdateAppDetailsUseCase,
    val deleteAppUseCase: DeleteAppUseCase
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var _dataState = MutableStateFlow(DataState())
    val dataState = _dataState.asStateFlow()

    var selectedAppGroup = mutableStateOf<AppGroup?>(null)

    var otherDevicesState = mutableStateOf<DeviceState?>(DeviceState())
    var otherMDMState =
        mutableStateOf<DeviceState?>(DeviceState())
    var phonesState = mutableStateOf<DeviceState?>(DeviceState())
    var phonesMDMState =
        mutableStateOf<DeviceState?>(DeviceState())

    var enableOtherMDMTraffic = mutableStateOf(true)
    var enablePhonesTraffic = mutableStateOf(false)
    var enablePhonesMDMTraffic = mutableStateOf(false)

    var reviewerNotes = mutableStateOf("")

    var selectedInstallerSources = mutableStateListOf<InstallerSource>()
    var installerSourcesList: List<InstallerSource> = emptyList()
    val tempInstallerSourcesList: SnapshotStateList<InstallerSource> = mutableStateListOf()

    var selectedSameCategoryApps = mutableStateListOf<App>()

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

    fun deleteApp() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            deleteAppUseCase.invoke(dataState.value.appInfo.id ?: 0)
                .onSuccess {
                    _uiEvent.emit(DefaultUiEvent.RecordDeleted("App deleted successfully"))
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    fun save() {
        viewModelScope.launch {
            var updatedModel = _dataState.value.appInfo.copy(
                appDescription = reviewerNotes.value,
                appGroupId = selectedAppGroup.value?.id,
                sources = selectedInstallerSources.map { it.id }
            )
            updatedModel = updatedModel.copy(
                categorization = updatedModel.categorization?.copy(
                    otherDevice = updatedModel.categorization.otherDevice?.copy(
                        categoryName = otherDevicesState.value?.selectedGuideline?.name,
                        categoryId = otherDevicesState.value?.selectedGuideline?.id,
                        appTypeNr = otherDevicesState.value?.selectedAppType?.appTypeId,
                        categoryLevel = otherDevicesState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = otherDevicesState.value?.manualScore
                    ),
                    phone = updatedModel.categorization.phone?.copy(
                        categoryName = phonesState.value?.selectedGuideline?.name,
                        categoryId = phonesState.value?.selectedGuideline?.id,
                        appTypeNr = phonesState.value?.selectedAppType?.appTypeId,
                        categoryLevel = phonesState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = phonesState.value?.manualScore
                    ),
                    otherMdmDevice = updatedModel.categorization.otherMdmDevice?.copy(
                        categoryName = otherMDMState.value?.selectedGuideline?.name,
                        categoryId = otherMDMState.value?.selectedGuideline?.id,
                        appTypeNr = otherMDMState.value?.selectedAppType?.appTypeId,
                        categoryLevel = otherMDMState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = otherMDMState.value?.manualScore
                    ),
                    otherPhoneMdmDevice = updatedModel.categorization.otherPhoneMdmDevice?.copy(
                        categoryName = phonesMDMState.value?.selectedGuideline?.name,
                        categoryId = phonesMDMState.value?.selectedGuideline?.id,
                        appTypeNr = phonesMDMState.value?.selectedAppType?.appTypeId,
                        categoryLevel = phonesMDMState.value?.selectedCategoryLevel?.categoryLevelCD,
                        manualScoreNr = phonesMDMState.value?.manualScore
                    ),
                    sameScoring = !enablePhonesTraffic.value,
                    sameScoringMDM = !enablePhonesMDMTraffic.value,
                    sameScoringOtherMDM = !enableOtherMDMTraffic.value
                )
            )
//            val gson = Gson()
//            val jsonString = gson.toJson(updatedModel)
//            Log.d("jun", jsonString)
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateAppDetailsUseCase.invoke(updatedModel)
                .onSuccess {
                    _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("App updated successfully"))
                }
                .onFailure {
                    _uiEvent.emit(DefaultUiEvent.Error(it.message.toString()))
                }
        }
    }

    fun updateDataSelection(commonDataState: CommonDataState) {
        selectedAppGroup.value =
            commonDataState.appGroupsList.firstOrNull { it.id == _dataState.value.appInfo.appGroupId }
        installerSourcesList = commonDataState.installerSourcesList
        populateCategoriesData(
            commonDataState.appTypesList,
            commonDataState.guidelinesCategoriesList.values.flatten()
        )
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

    private fun populateCategoriesData(
        appTypes: List<AppType>,
        appGuidelineCategories: List<AppGuidelineCategory>
    ) {
        val appInfo = _dataState.value.appInfo
        appInfo.categorization?.let {

            enableOtherMDMTraffic.value = it.sameScoringOtherMDM == false
            enablePhonesTraffic.value = it.sameScoring == false
            enablePhonesMDMTraffic.value = it.sameScoringMDM == false

            it.otherPhoneMdmDevice?.let {
                phonesMDMState.value = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
            }

            it.otherMdmDevice?.let {
                val state = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
                updateOtherMDMState(state)
            }

            it.phone?.let {
                phonesState.value = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
            }

            it.otherDevice?.let {
                val state = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = AppCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
                updateOtherDeviceState(state)
            }
        }
    }

    private fun getDetails(id: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppDetailsUseCase.invoke(id).onSuccess {
                setAppDetailsState(it)
                reviewerNotes.value = it.appDescription ?: ""
                getEventsCount(1)
                getEventsCount(2)
                getAppEvents()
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

    private fun getAppInstallerSourcesList(id: Int) {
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

    private fun getEventsCount(categoryId: Int) {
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

    private fun getAppEvents() {
        viewModelScope.launch {
            getAppEventsUseCase.invoke(
                GetAppEventsRequest(
                    appTitle = _dataState.value.appInfo.appTitle ?: "",
                    appPackageName = _dataState.value.appInfo.appPackageName ?: "",
                    appPlatform = _dataState.value.appInfo.appPlatform ?: "",
                    limit = 5
                )
            ).onSuccess { result ->
                val state = if (result.isEmpty()) DataState.NoDataFound else DataState.Success
                setAppEventsState(state, result)
            }.onFailure { error ->
                setAppEventsState(DataState.Error(error.message ?: ""), emptyList())
            }
        }
    }

    private fun setAppEventsState(state: DataState, data: List<Event>) {
        _dataState.update {
            it.copy(appEventsState = state, appEventsList = data)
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
    val sameCategoryAppsList: List<App> = emptyList(),

    val appEventsState: DataState = DataState.Loading,
    val appEventsList: List<Event> = emptyList()

)

data class DeviceState(
    val selectedGuideline: AppGuidelineCategory? = null,
    val selectedAppType: AppType? = null,
    val selectedCategoryLevel: AppCategoryLevel? = null,
    val manualScore: String? = null
)