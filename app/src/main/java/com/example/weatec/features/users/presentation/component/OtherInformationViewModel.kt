package com.example.weatec.features.users.presentation.component

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.GroupFilterRequest
import com.example.weatec.features.users.data.api.WmrcGroupData
import com.example.weatec.features.users.domain.OtherInfo
import com.example.weatec.features.users.domain.use_case.GetGroupFilterUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcGroupUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class OtherInformationViewModel @Inject constructor(
    val isUpdatingUser: Boolean,
    private val getGroupFilterUseCase: GetGroupFilterUseCase,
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
    var otherInfo by mutableStateOf(OtherInfo())

    var selectedCongregation by mutableStateOf<GroupFilterData?>(null)
    var selectedWmrcGroup by mutableStateOf<WmrcGroupData?>(null)

    private var _otherInfoState = MutableStateFlow(OtherInfoState())
    val otherInfoState = _otherInfoState.asStateFlow()

    val tempDivisionList: SnapshotStateList<GroupFilterData> = mutableStateListOf()

    fun updateTempDivisionList() {
        tempDivisionList.clear()
        tempDivisionList.addAll(otherInfoState.value.congregationGroupsList.filterNot { otherInfo.temporaryDivisionAccess.contains(it) })
    }


    private fun getCongregationGroupsList() {
        setCongregationGroupsState(DataState.Loading, emptyList())
        viewModelScope.launch {
            getGroupFilterUseCase.invoke(
                GroupFilterRequest(activeYN = "Y","false","CONGREGATION")
            ).onSuccess {
                tempDivisionList.addAll(it)
                setCongregationGroupsState(DataState.Success, it)
            }.onFailure {
                setCongregationGroupsState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }
    fun setCongregationGroupsState(state: DataState, data: List<GroupFilterData>) {
        _otherInfoState.update {
            it.copy(congregationGroupsState = state, congregationGroupsList = data)
        }
    }


    fun getWmrcGroupList(id: Int, forDialog: Boolean) {
        if (id == -1){
            setWmrcGroupsState(DataState.Success, emptyList(), forDialog)
            return
        }
        setWmrcGroupsState(DataState.Loading, emptyList(), forDialog)
        viewModelScope.launch {
            getWmrcGroupUseCase.invoke(id).onSuccess {
                setWmrcGroupsState(DataState.Success, it, forDialog)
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
    val congregationGroupsList: List<GroupFilterData> = emptyList(),

    val wmrcGroupState: DataState = DataState.Loading,
    val wmrcGroupsList: List<WmrcGroupData> = emptyList(),

    val dialogWmrcGroupState: DataState = DataState.Loading,
    val dialogWmrcGroupsList: List<WmrcGroupData> = emptyList(),
)