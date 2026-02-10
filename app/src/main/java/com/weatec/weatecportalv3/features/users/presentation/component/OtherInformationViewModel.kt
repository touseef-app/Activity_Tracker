package com.weatec.weatecportalv3.features.users.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.features.users.data.UserType
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.Division
import com.weatec.weatecportalv3.features.congregation_groups.data.DivisionAccess
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.users.domain.OtherInfo
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetDivisionAccessUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetGroupsWmrcUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetTempDivisionAccessUseCase
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetWmrcGroupUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class OtherInformationViewModel @Inject constructor(
    val isUpdatingUser: Boolean,
    private val getCongregationGroupsUseCase: GetCongregationGroupsUseCase,
    private val getWmrcGroupUseCase: GetWmrcGroupUseCase,
    private val getGroupsWmrcUseCase: GetGroupsWmrcUseCase,
    private val getDivisionAccessUseCase: GetDivisionAccessUseCase,
    private val getTempDivisionAccessUseCase: GetTempDivisionAccessUseCase,
) : ViewModel() {

    init {
        viewModelScope.launch {
            delay(100)
//            tempDivisionList.clear()
//            otherInfo = OtherInfo()
            if (!isUpdatingUser){
                /*Log.d("MainClass", "not updating the user")
                getCongregationGroupsList()*/
                if(AppState.currentUser.value?.role == UserType.ADMIN.label){
                    getCongregationGroupsList()
                }else{
                    getCongregationGroupsWmrc(AppState.currentUser.value?.userId ?: -1)
                }
                if(AppState.currentUser.value?.role == UserType.ADMIN.label){
                    getDivisionAccess(AppState.currentUser.value?.userId ?: -1)
                    getTempDivisionAccess(AppState.currentUser.value?.userId ?: -1)
                }
            }
        }
    }

    val validateForm = mutableStateOf(false)
    private val _focusField = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val focusField: SharedFlow<String> = _focusField

    fun requestFocus(key: String) {
        _focusField.tryEmit(key)
    }
    var otherInfo by mutableStateOf(OtherInfo())

    var selectedCongregation by mutableStateOf<CongregationGroup?>(null)
    var selectedWmrcGroup by mutableStateOf<WmrcGroupData?>(null)

    private var _otherInfoState = MutableStateFlow(OtherInfoState())
    val otherInfoState = _otherInfoState.asStateFlow()

    val divisionAccessList: SnapshotStateList<Division> = mutableStateListOf()
    val tempDivisionAccessList: SnapshotStateList<Division> = mutableStateListOf()

    fun updateDivisionList() {
        // Keep only options not already selected, comparing by 'value' since objects may differ due to different cancelable flag
        val selectedValues = otherInfo.divisionAccess.mapNotNull { it.value }.toSet()

        divisionAccessList.clear()
        divisionAccessList.addAll(
            (otherInfoState.value.divisionAccess?.allGroups ?: emptyList())
                .filter { it.value !in selectedValues }
        )
    }

    fun updateTempDivisionList() {
        // Keep only options not already selected, comparing by 'value' since objects may differ due to different cancelable flag
        val selectedValues = otherInfo.tempDivisionAccess.mapNotNull { it.value }.toSet()

        tempDivisionAccessList.clear()
        tempDivisionAccessList.addAll(
            (otherInfoState.value.tempDivisionAccess?.allGroups ?: emptyList())
                .filter { it.value !in selectedValues }
        )
    }


    private fun getCongregationGroupsList() {
        setCongregationGroupsState(DataState.Loading, emptyList())
        setCongregationGroupsStateForDialog(DataState.Loading, emptyList())
        viewModelScope.launch {
            getCongregationGroupsUseCase.invoke(
                GetCongregationGroupsRequest(
                    activeYN = "Y",
                    "false",
                    "CONGREGATION",
                    sort = "name_tx",
                    order = "asc"
                )
            ).onSuccess {
//                tempDivisionList.addAll(it)
                setCongregationGroupsState(DataState.Success, it)
                setCongregationGroupsStateForDialog(DataState.Success, it)
            }.onFailure {
                setCongregationGroupsState(DataState.Error(it.message ?: ""), emptyList())
                setCongregationGroupsStateForDialog(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    fun setCongregationGroupsState(state: DataState, data: List<CongregationGroup>) {
        _otherInfoState.update {
            it.copy(congregationGroupsState = state, congregationGroupsList = data)
        }
    }
    fun getCongregationGroupsListForDialog() {
        setCongregationGroupsStateForDialog(DataState.Loading, emptyList())
        viewModelScope.launch {
            getCongregationGroupsUseCase.invoke(
                GetCongregationGroupsRequest(
                    activeYN = "Y",
                    "false",
                    "CONGREGATION",
                    sort = "name_tx",
                    order = "asc"
                )
            ).onSuccess {
                setCongregationGroupsStateForDialog(DataState.Success, it)
            }.onFailure {
                setCongregationGroupsStateForDialog(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    fun setCongregationGroupsStateForDialog(state: DataState, data: List<CongregationGroup>) {
        _otherInfoState.update {
            it.copy(dialogCongregationGroupsState =  state, dialogCongregationGroupsList = data)
        }
    }

    private fun getCongregationGroupsWmrc(userId: Int) {
        setCongregationGroupsState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getGroupsWmrcUseCase.invoke(userId)
                .onSuccess {
                    setCongregationGroupsState(DataState.Success, it)
                }
                .onFailure {
                    setCongregationGroupsState(
                        DataState.Error(it.message ?: ""),
                        emptyList()
                    )
                }
        }
    }


    private fun getDivisionAccess(userId: Int) {
        setDivisionAccessState(DataState.Loading, null)
        viewModelScope.launch {
            getDivisionAccessUseCase.invoke(userId).onSuccess { result ->
                setDivisionAccessState(DataState.Success, result)
                populateDivisionAccess()
            }.onFailure {
                setDivisionAccessState(DataState.Error(it.message ?: ""), null)
            }
        }
    }
    fun setDivisionAccessState(state: DataState, data: DivisionAccess?) {
        _otherInfoState.update {
            it.copy(divisionAccessState = state, divisionAccess = data)
        }
    }

    fun populateDivisionAccess(){
        val result = _otherInfoState.value.divisionAccess
        result?.let {
            if (result.selected.isNotEmpty()) {
                otherInfo = otherInfo.copy(divisionAccess = result.selected)
                // Filter out already selected divisions based on 'value'
                val selectedValues = result.selected.mapNotNull { division -> division.value }.toSet()
                divisionAccessList.addAll(
                    result.allGroups.filter { group -> group.value !in selectedValues }
                )
            } else{
                otherInfo = otherInfo.copy(divisionAccess = emptyList())
                // No selections yet, add all groups
                divisionAccessList.addAll(result.allGroups)
            }
        }
    }

    private fun getTempDivisionAccess(userId: Int) {
        setTempDivisionAccessState(DataState.Loading, null)
        viewModelScope.launch {
            getTempDivisionAccessUseCase.invoke(userId).onSuccess { result ->
                setTempDivisionAccessState(DataState.Success, result)
                populateTempDivisionAccess()
            }.onFailure {
                setTempDivisionAccessState(DataState.Error(it.message ?: ""), null)
            }
        }
    }
    fun populateTempDivisionAccess(){
        val result = _otherInfoState.value.tempDivisionAccess
        result?.let {
            if (result.selected.isNotEmpty()) {
                otherInfo = otherInfo.copy(tempDivisionAccess = result.selected)
                // Filter out already selected divisions based on 'value'
                val selectedValues = result.selected.mapNotNull { division -> division.value }.toSet()
                tempDivisionAccessList.addAll(
                    result.allGroups.filter { group -> group.value !in selectedValues }
                )
            } else {
                otherInfo = otherInfo.copy(tempDivisionAccess = emptyList())
                // No selections yet, add all groups
                tempDivisionAccessList.addAll(result.allGroups)
            }
        }
    }
    fun setTempDivisionAccessState(state: DataState, data: DivisionAccess?) {
        _otherInfoState.update {
            it.copy(tempDivisionAccessState = state, tempDivisionAccess = data)
        }
    }


    fun getWmrcGroupList(id: Int, forDialog: Boolean, autoSelect: Boolean = false) {
        if (id == -1){
            setWmrcGroupsState(DataState.Success, emptyList(), forDialog)
            return
        }
        setWmrcGroupsState(DataState.Loading, emptyList(), forDialog)
        viewModelScope.launch {
            getWmrcGroupUseCase.invoke(id).onSuccess { data ->
                setWmrcGroupsState(DataState.Success, data, forDialog)
                if (autoSelect && data.size == 1){
                    otherInfo = otherInfo.copy(wmrcGroup = data.first())
                }
            }.onFailure {
                setWmrcGroupsState(DataState.Error(it.message ?: ""), emptyList(), forDialog)
            }
        }
    }
    fun setWmrcGroupsState(state: DataState, data: List<WmrcGroupData>, forDialog: Boolean) {
        _otherInfoState.update {
            if (forDialog){
                it.copy(dialogWmrcGroupState = state, dialogWmrcGroupsList = data)
            } else{
                it.copy(wmrcGroupState = state, wmrcGroupsList = data)
            }
        }
    }

}


data class OtherInfoState(
    val congregationGroupsState: DataState = DataState.Loading,
    val congregationGroupsList: List<CongregationGroup> = emptyList(),

    val divisionAccessState: DataState = DataState.Loading,
    val divisionAccess: DivisionAccess? = null,

    val tempDivisionAccessState: DataState = DataState.Loading,
    val tempDivisionAccess: DivisionAccess? = null,

    val wmrcGroupState: DataState = DataState.Loading,
    val wmrcGroupsList: List<WmrcGroupData> = emptyList(),

    val dialogWmrcGroupState: DataState = DataState.Loading,
    val dialogWmrcGroupsList: List<WmrcGroupData> = emptyList(),

    val dialogCongregationGroupsState: DataState = DataState.Idle,
    val dialogCongregationGroupsList: List<CongregationGroup> = emptyList(),
)