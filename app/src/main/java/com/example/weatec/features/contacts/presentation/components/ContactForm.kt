package com.example.weatec.features.contacts.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.R
import com.example.weatec.core.data.DataState
import com.example.weatec.core.presentation.FormDropdown
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.core.utils.PhoneNumberVisualTransformation
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.core.utils.ZipCodeValidator
import com.example.weatec.features.contacts.data.Contact
import com.example.weatec.features.contacts.data.ContactInfo
import com.example.weatec.features.contacts.data.toContactInfo
import com.example.weatec.features.users.data.api.StateData
import com.example.weatec.features.users.domain.use_case.GetAllStatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Composable
fun ContactForm(viewModel: ContactFormViewModel, modifier: Modifier = Modifier) {

    val addNewContactState by viewModel.addNewContactState.collectAsState()

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {

        item {}

        item {
            FormTextField(
                value = viewModel.contactInfo.fullName ?: "",
                onValueChange = {
                    viewModel.contactInfo = viewModel.contactInfo.copy(fullName = it)
                },
                label = stringResource(R.string.full_name) + " *",
                validator = NotEmptyValidator(stringResource(R.string.full_name)),
                isFormSubmit = viewModel.validateForm.value,
            )
        }

        item {
            FormTextField(
                value = viewModel.contactInfo.companyName ?: "", onValueChange = {
                    viewModel.contactInfo = viewModel.contactInfo.copy(companyName = it)
                }, label = stringResource(R.string.company_name)
            )
        }

        item {
            FormTextField(
                value = viewModel.contactInfo.email ?: "",
                onValueChange = {
                    viewModel.contactInfo = viewModel.contactInfo.copy(email = it)
                },
                label = stringResource(R.string.email) + " *",
                validator = EmailValidator(),
                isFormSubmit = viewModel.validateForm.value,
                keyboardType = KeyboardType.Email,
            )
        }

        item {
            FormTextField(
                value = viewModel.contactInfo.alternateEmail,
                onValueChange = {
                    viewModel.contactInfo = viewModel.contactInfo.copy(alternateEmail = it)
                },
                label = stringResource(R.string.alternate_email),
                validator = EmailValidator(isNullable = true),
                keyboardType = KeyboardType.Email,
            )
        }

        item {
            FormTextField(
                value = viewModel.contactInfo.address, onValueChange = {
                    viewModel.contactInfo = viewModel.contactInfo.copy(address = it)
                }, label = stringResource(R.string.address)
            )
        }

        item {
            FormTextField(
                value = viewModel.contactInfo.city, onValueChange = {
                    viewModel.contactInfo = viewModel.contactInfo.copy(city = it)
                }, label = stringResource(R.string.city)
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = viewModel.contactInfo.zipCode,
                    onValueChange = {
                        viewModel.contactInfo = viewModel.contactInfo.copy(zipCode = it)
                    },
                    label = stringResource(R.string.zip_code),
                    validator = ZipCodeValidator,
                    keyboardType = KeyboardType.Number
                )

                FormDropdown<StateData>(
                    addNewContactState.statesList,
                    selectedOption = viewModel.contactInfo.state,
                    onOptionSelected = {
                        viewModel.contactInfo = viewModel.contactInfo.copy(state = it)
                    },
                    getLabel = { it.name ?: "" },
                    label = stringResource(R.string.state),
                    isLoading = addNewContactState.statesListState == DataState.Loading,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = viewModel.contactInfo.phone ?: "",
                    onValueChange = {
                        viewModel.contactInfo = viewModel.contactInfo.copy(phone = it)
                    },
                    label = stringResource(R.string.phone),
                    validator = PhoneValidator,
                    visualTransformation = PhoneNumberVisualTransformation(),
                    keyboardType = KeyboardType.Phone,
                )
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = viewModel.contactInfo.cell ?: "",
                    onValueChange = {
                        viewModel.contactInfo = viewModel.contactInfo.copy(cell = it)
                    },
                    label = stringResource(R.string.cell),
                    validator = PhoneValidator,
                    visualTransformation = PhoneNumberVisualTransformation(),
                    keyboardType = KeyboardType.Phone,
                )
            }
        }

        item {}
    }
}

@HiltViewModel
class ContactFormViewModel @Inject constructor(
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {


    private var _addNewContactState = MutableStateFlow(AddNewContactState())
    val addNewContactState = _addNewContactState.asStateFlow()

    var contactInfo by mutableStateOf(ContactInfo())

    val validateForm = mutableStateOf(false)

    init {
        getStatesList()
    }

    fun populate(contact: Contact) {
        val stateData =
            _addNewContactState.value.statesList.find { it.abbreviation == contact.state }
        contactInfo = contact.toContactInfo().copy(
            state = stateData ?: StateData(abbreviation = contact.state),
        )
    }

    private fun getStatesList() {
        viewModelScope.launch {
            setStatesListState(DataState.Loading, emptyList())
            getAllStatesUseCase.invoke().onSuccess {
                setStatesListState(DataState.Success, it)
            }.onFailure {
                setStatesListState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setStatesListState(state: DataState, data: List<StateData>) {
        _addNewContactState.update {
            it.copy(statesListState = state, statesList = data)
        }
    }

    fun validateForm(): ContactInfo? {
        validateForm.value = true
        if (contactInfo.fullName.isEmpty() || !contactInfo.phone.isEmpty() && !PhoneValidator.validate(
                contactInfo.phone
            ).isValid || !contactInfo.cell.isEmpty() && !PhoneValidator.validate(contactInfo.cell).isValid || !EmailValidator().validate(
                contactInfo.email
            ).isValid || !contactInfo.alternateEmail.isEmpty() && !EmailValidator().validate(
                contactInfo.alternateEmail
            ).isValid
        ) {
            return null
        }
        validateForm.value = false
        return contactInfo
    }
}

data class AddNewContactState(

    val statesListState: DataState = DataState.Loading,
    val statesList: List<StateData> = emptyList(),

    )

