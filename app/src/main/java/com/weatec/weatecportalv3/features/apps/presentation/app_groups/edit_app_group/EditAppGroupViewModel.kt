package com.weatec.weatecportalv3.features.apps.presentation.app_groups.edit_app_group

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.data.DefaultUiEvent
import com.weatec.weatecportalv3.features.apps.data.App
import com.weatec.weatecportalv3.features.apps.data.AppCategorization
import com.weatec.weatecportalv3.features.settings.data.RefCategoryLevel
import com.weatec.weatecportalv3.features.apps.data.AppDeviceCategory
import com.weatec.weatecportalv3.features.apps.data.AppGroup
import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.data.AppType
import com.weatec.weatecportalv3.features.apps.data.DeviceState
import com.weatec.weatecportalv3.features.apps.data.api.UpdateAppGroupRequest
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppGroupDetailUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.GetAppsInGroupUseCase
import com.weatec.weatecportalv3.features.apps.domain.usecase.UpdateAppGroupUseCase
import com.weatec.weatecportalv3.features.apps.navigation.EditAppGroup
import com.weatec.weatecportalv3.features.apps.presentation.edit_app_screen.CommonDataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditAppGroupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val updateAppGroupUseCase: UpdateAppGroupUseCase,
    private val getAppsInGroupUseCase: GetAppsInGroupUseCase,
    private val getAppGroupDetailUseCase: GetAppGroupDetailUseCase,
) : ViewModel() {
    val appGroupId: Int = checkNotNull(savedStateHandle.toRoute<EditAppGroup>().appGroupId)

    val showLoader = mutableStateOf(true)
    val showUpdateGroupLoader = mutableStateOf(false)
    val appGroupName = mutableStateOf("")
    val validateForm = mutableStateOf(false)

    private var _dataState = MutableStateFlow(GroupState())
    val dataState = _dataState.asStateFlow()

    var otherDevicesState = mutableStateOf<DeviceState?>(DeviceState())
    val phonesState = mutableStateOf<DeviceState?>(DeviceState())

    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    val enablePhonesTraffic = mutableStateOf(false)

    var currentPage: Int = 1
    var totalPages: Int = 1

    private var _appsInGroup = mutableStateOf<List<App>>(emptyList())
    val appsInGroup: State<List<App>> = _appsInGroup

    init {
        getAppGroupDetail()
        getAppsInGroup(currentPage)
    }

    fun loadNextPage() {
        if (currentPage < totalPages) {
            getAppsInGroup(currentPage + 1)
        }
    }

    fun updateAppGroup() {
        viewModelScope.launch {
            setUpdateGroupState(DataState.Loading)
            updateAppGroupUseCase.invoke(
                groupId = appGroupId,
                body = UpdateAppGroupRequest(
                    activeYN = dataState.value.appGroupDetail.activeYn ?: "",
                    appGroupName = appGroupName.value,
                    appIds = appsInGroup.value.mapNotNull { it.id },
                    categorization = AppCategorization(
                        otherDevice = AppDeviceCategory(
                            deviceTypeNr = 1,
                            categoryName = otherDevicesState.value?.selectedGuideline?.name,
                            categoryId = otherDevicesState.value?.selectedGuideline?.id,
                            appTypeNr = otherDevicesState.value?.selectedAppType?.appTypeId,
                            categoryLevel = otherDevicesState.value?.selectedCategoryLevel?.categoryLevelCD,
                            manualScoreNr = otherDevicesState.value?.manualScore,
                            appTypeName = otherDevicesState.value?.selectedAppType?.name
                        ),
                        phone = AppDeviceCategory(
                            deviceTypeNr = 2,
                            categoryName = phonesState.value?.selectedGuideline?.name,
                            categoryId = phonesState.value?.selectedGuideline?.id,
                            appTypeNr = phonesState.value?.selectedAppType?.appTypeId,
                            categoryLevel = phonesState.value?.selectedCategoryLevel?.categoryLevelCD,
                            manualScoreNr = phonesState.value?.manualScore,
                            appTypeName = otherDevicesState.value?.selectedAppType?.name
                        ),
                        sameScoring = !enablePhonesTraffic.value
                    )
                )
            ).onSuccess { result ->
                setUpdateGroupState(DataState.SuccessWithMessage(result))
            }.onFailure { error ->
                setUpdateGroupState(DataState.Error(error.message.toString()))
            }
        }
    }

    private fun getAppsInGroup(page: Int) {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppsInGroupUseCase.invoke(groupId = appGroupId.toString(), order = "desc", page = page, null
            ).onSuccess { result ->
                _appsInGroup.value += result.data ?: emptyList()
                currentPage = result.currentPage
                totalPages = result.totalPages
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    fun addApps(apps: List<App>){

        val newApps = apps.filter { newApp -> _appsInGroup.value.none { it.id == newApp.id } }
        _appsInGroup.value += newApps
    }

    fun removeApp(app: App){
        _appsInGroup.value -= app
    }

    private fun getAppGroupDetail() {
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            getAppGroupDetailUseCase.invoke(groupId = appGroupId
            ).onSuccess { result ->
                result.firstOrNull()?.let {
                    appGroupName.value = it.name ?: ""
                    it.categorization?.sameScoring?.let{ sameScoring ->
                        Log.d("MAinClass","getAppGroupDetail sameScoring = $sameScoring")
                        enablePhonesTraffic.value = !sameScoring
                    }

                    val appGroup: AppGroup
                    if (it.categorization == null){
                        // If categorization is null set default values
                        appGroup = it.copy(categorization = AppCategorization(
                            otherDevice = AppDeviceCategory(
                                categoryId = 163,
                                manualScoreNr = "0",
                                appTypeNr = 3,
                                categoryLevel = "Green"
                            ),
                            phone = AppDeviceCategory(
                                categoryId = 163,
                                manualScoreNr = "0",
                                appTypeNr = 3,
                                categoryLevel = "Green"
                            )
                        )
                        )

                    } else{
                        appGroup = it
                    }
                    setAppGroupDetailsState(appGroup)
                }
                _uiEvent.emit(DefaultUiEvent.Success)

            }.onFailure { error ->
                _uiEvent.emit(DefaultUiEvent.Error(error.message.toString()))
            }
        }
    }

    private fun setAppGroupDetailsState(data: AppGroup) {
        _dataState.update {
            it.copy(appGroupDetail = data)
        }
    }

    private fun setUpdateGroupState(state: DataState) {
        _dataState.update {
            it.copy(updateGroupState = state)
        }
    }

    fun updateDataSelection(commonDataState: CommonDataState) {
        populateCategoriesData(
            commonDataState.appTypesList, commonDataState.guidelinesCategoriesList.values.flatten()
        )
    }

    private fun populateCategoriesData(
        appTypes: List<AppType>, appGuidelineCategories: List<AppGuidelineCategory>
    ) {
        val appGroupInfo = _dataState.value.appGroupDetail
        appGroupInfo.categorization?.let {

            it.phone?.let {
                phonesState.value = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
            }

            it.otherDevice?.let {
                val state = DeviceState(
                    selectedGuideline = appGuidelineCategories.firstOrNull { cat -> cat.id == it.categoryId },
                    selectedAppType = appTypes.firstOrNull { type -> type.appTypeId == it.appTypeNr },
                    selectedCategoryLevel = RefCategoryLevel(categoryLevelCD = it.categoryLevel),
                    manualScore = it.manualScoreNr
                )
                updateOtherDeviceState(state)
            }
        }

    }


    fun updateOtherDeviceState(deviceState: DeviceState?) {
        otherDevicesState.value = deviceState
        if (!enablePhonesTraffic.value) {
            phonesState.value = deviceState
        }
    }

    fun updatePhoneState(deviceState: DeviceState?) {
        phonesState.value = deviceState
    }

    fun enableDisablePhonesTraffic(enable: Boolean) {
        enablePhonesTraffic.value = enable
        if (!enable) {
            phonesState.value = otherDevicesState.value
        }
    }

}

data class GroupState(
    val appGroupDetail: AppGroup = AppGroup(),
    val updateGroupState: DataState = DataState.Idle,

    )

