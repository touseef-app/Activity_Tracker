package com.weatec.weatecportalv3.features.users.presentation.component

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.features.congregation_groups.data.CongregationGroup
import com.weatec.weatecportalv3.features.congregation_groups.data.api.GetCongregationGroupsRequest
import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.users.domain.OtherInfo
import com.weatec.weatecportalv3.features.congregation_groups.domain.use_case.GetCongregationGroupsUseCase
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
) : ViewModel() {

    init {
        viewModelScope.launch {
            delay(100)
            if (!isUpdatingUser){
                Log.d("MainClass", "not updating the user")
                getCongregationGroupsList()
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

    val tempDivisionList: SnapshotStateList<CongregationGroup> = mutableStateListOf()

    fun updateTempDivisionList() {
        tempDivisionList.clear()
        tempDivisionList.addAll(otherInfoState.value.congregationGroupsList.filterNot { otherInfo.temporaryDivisionAccess.contains(it) })
    }


    private fun getCongregationGroupsList() {
        setCongregationGroupsState(DataState.Loading, emptyList())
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
                tempDivisionList.addAll(it)
                setCongregationGroupsState(DataState.Success, it)
            }.onFailure {
                setCongregationGroupsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    fun setCongregationGroupsState(state: DataState, data: List<CongregationGroup>) {
        _otherInfoState.update {
            it.copy(congregationGroupsState = state, congregationGroupsList = data)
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

    val wmrcGroupState: DataState = DataState.Loading,
    val wmrcGroupsList: List<WmrcGroupData> = emptyList(),

    val dialogWmrcGroupState: DataState = DataState.Loading,
    val dialogWmrcGroupsList: List<WmrcGroupData> = emptyList(),
)