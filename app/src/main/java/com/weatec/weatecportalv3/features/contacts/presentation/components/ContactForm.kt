package com.weatec.weatecportalv3.features.contacts.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.DataState
import com.weatec.weatecportalv3.core.presentation.FormDropdown
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.utils.EmailValidator
import com.weatec.weatecportalv3.core.utils.NotEmptyValidator
import com.weatec.weatecportalv3.core.utils.PhoneNumberVisualTransformation
import com.weatec.weatecportalv3.core.utils.PhoneValidator
import com.weatec.weatecportalv3.core.utils.ZipCodeValidator
import com.weatec.weatecportalv3.features.contacts.data.Contact
import com.weatec.weatecportalv3.features.contacts.data.ContactInfo
import com.weatec.weatecportalv3.features.contacts.data.toContactInfo
import com.weatec.weatecportalv3.core.data.StateData
import com.weatec.weatecportalv3.features.users.domain.use_case.GetAllStatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Composable
fun ContactForm(viewModel: ContactFormViewModel) {

    val formState by viewModel.formState.collectAsState()

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {

        FormTextField(
            value = viewModel.contactInfo.fullName ?: "",
            onValueChange = {
                viewModel.contactInfo = viewModel.contactInfo.copy(fullName = it)
            },
            label = stringResource(R.string.full_name) + " *",
            validator = NotEmptyValidator(stringResource(R.string.full_name)),
            isFormSubmit = viewModel.validateForm.value,
        )

        FormTextField(
            value = viewModel.contactInfo.companyName ?: "", onValueChange = {
                viewModel.contactInfo = viewModel.contactInfo.copy(companyName = it)
            }, label = stringResource(R.string.company_name)
        )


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


        FormTextField(
            value = viewModel.contactInfo.alternateEmail,
            onValueChange = {
                viewModel.contactInfo = viewModel.contactInfo.copy(alternateEmail = it)
            },
            label = stringResource(R.string.alternate_email),
            validator = EmailValidator(isNullable = true),
            keyboardType = KeyboardType.Email,
        )


        FormTextField(
            value = viewModel.contactInfo.address, onValueChange = {
                viewModel.contactInfo = viewModel.contactInfo.copy(address = it)
            }, label = stringResource(R.string.address)
        )


        FormTextField(
            value = viewModel.contactInfo.city, onValueChange = {
                viewModel.contactInfo = viewModel.contactInfo.copy(city = it)
            }, label = stringResource(R.string.city)
        )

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
                validator = ZipCodeValidator(),
                keyboardType = KeyboardType.Number
            )

            FormDropdown<StateData>(
                formState.statesList,
                selectedOption = viewModel.contactInfo.state,
                onOptionSelected = {
                    viewModel.contactInfo = viewModel.contactInfo.copy(state = it)
                },
                getLabel = { it.name ?: "" },
                label = stringResource(R.string.state),
                placeholder = "Select...",
                isLoading = formState.statesListState == DataState.Loading,
                modifier = Modifier.weight(1f),
                validator = null,
            )
        }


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
                validator = PhoneValidator(),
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
                validator = PhoneValidator(),
                visualTransformation = PhoneNumberVisualTransformation(),
                keyboardType = KeyboardType.Phone,
            )
        }


    }
}

@HiltViewModel
class ContactFormViewModel @Inject constructor(
    private val getAllStatesUseCase: GetAllStatesUseCase,
) : ViewModel() {


    private var _formState = MutableStateFlow(ContactFormState())
    val formState = _formState.asStateFlow()

    var contactInfo by mutableStateOf(ContactInfo())

    val validateForm = mutableStateOf(false)
    val isUpdating = mutableStateOf(false)
    val updatingContactState = mutableStateOf("")

    init {
        getStatesList()
    }

    fun populate(contact: Contact) {
        val stateData =
            _formState.value.statesList.find { it.abbreviation == contact.state }
        contactInfo = contact.toContactInfo().copy(
            state = stateData ?: StateData(abbreviation = contact.state),
        )
    }

    private fun getStatesList() {
        viewModelScope.launch {
            setStatesListState(DataState.Loading, emptyList())
            getAllStatesUseCase.invoke().onSuccess {
                setStatesListState(DataState.Success, it)
                if (isUpdating.value){
                    // statesList is empty while populating the data so update contactInfo after receiving the states list
                    val stateData =
                        _formState.value.statesList.find { it.abbreviation == updatingContactState.value }
                    contactInfo = contactInfo.copy(state = stateData ?: StateData(abbreviation = updatingContactState.value),
                    )
                }
            }.onFailure {
                setStatesListState(DataState.Error(it.message ?: ""), emptyList())
            }
        }
    }

    private fun setStatesListState(state: DataState, data: List<StateData>) {
        _formState.update {
            it.copy(statesListState = state, statesList = data)
        }
    }

    fun validateForm(): ContactInfo? {
        validateForm.value = true
        if (contactInfo.fullName.isEmpty() || (!contactInfo.phone.isEmpty() && !PhoneValidator().validate(
                contactInfo.phone
            ).isValid) || (!contactInfo.cell.isEmpty() && !PhoneValidator().validate(contactInfo.cell).isValid || !EmailValidator().validate(
                contactInfo.email
            ).isValid) || (!contactInfo.alternateEmail.isEmpty() && !EmailValidator().validate(
                contactInfo.alternateEmail
            ).isValid) || (!contactInfo.zipCode.isEmpty() && !ZipCodeValidator().validate(
                contactInfo.zipCode
            ).isValid)
        ) {
            return null
        }
        validateForm.value = false
        return contactInfo
    }
}

data class ContactFormState(

    val statesListState: DataState = DataState.Loading,
    val statesList: List<StateData> = emptyList(),

    )

