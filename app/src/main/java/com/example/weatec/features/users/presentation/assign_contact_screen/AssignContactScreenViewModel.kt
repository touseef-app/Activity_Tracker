package com.example.weatec.features.users.presentation.assign_contact_screen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DataState
import com.example.weatec.features.incidents.data.User
import com.example.weatec.features.incidents.data.UserType
import com.example.weatec.features.users.data.api.Contact
import com.example.weatec.features.users.data.api.GroupFilterData
import com.example.weatec.features.users.data.api.GroupFilterRequest
import com.example.weatec.features.users.data.api.WmrcGroupData
import com.example.weatec.features.users.domain.use_case.GetContactsUseCase
import com.example.weatec.features.users.domain.use_case.GetWmrcGroupUseCase
import com.example.weatec.features.users.presentation.component.OtherInfoState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AssignContactScreenViewModel @Inject constructor(
    private val getContactsUseCase: GetContactsUseCase,
) : ViewModel() {

    private var _assignContactState = MutableStateFlow(AssignContactState())
    val assignContactState = _assignContactState.asStateFlow()

    val showLoader =  mutableStateOf(true)

    var currentPage: Int = 1
    var totalPages: Int = 1

    fun loadNextPage() {
        if (currentPage < totalPages) {
            currentPage += 1
            getContactsList(currentPage)
        }
    }

    init {
        viewModelScope.launch {
            delay(100)
            getContactsList(page = currentPage)
        }
    }

    private fun getContactsList(page: Int) {
        setContactsState(DataState.Loading)
        viewModelScope.launch {
            getContactsUseCase.invoke(
                page = page, perPage = 10, order = "desc", select = "contact_id,name_tx,company_tx,email_tx,phone_tx,cell_tx,address_tx,city_tx,state_tx,zip_tx"
            ).onSuccess {
                setContactsState(DataState.Success)
                setContactsList(it.data ?: emptyList())
                currentPage = it.currentPage
                totalPages = it.totalPages
            }.onFailure {
                setContactsState(DataState.Error(it.message ?: ""))
            }
        }
    }
    private fun setContactsState(state: DataState) {
        _assignContactState.update {
            it.copy(contactsListState = state)
        }
    }
    private fun setContactsList(data: List<Contact>) {
        _assignContactState.update {
            it.copy(contactsList = it.contactsList + data)
        }
    }
    private val _users = mutableStateOf<List<User>>(
        listOf(
            User("Jonathan 1", UserType.ADMIN),
            User("Jonathan 2", UserType.WMRC),
            User("Jonathan 3", UserType.USER),
            User("Jonathan 4", UserType.APP_REVIEWER),
            User("Jonathan 5", UserType.INITIAL_REVIEW),
        )
    )
    val users: State<List<User>> = _users

}
data class AssignContactState(

    val contactsListState: DataState = DataState.Loading,
    val contactsList: List<Contact> = emptyList(),
)