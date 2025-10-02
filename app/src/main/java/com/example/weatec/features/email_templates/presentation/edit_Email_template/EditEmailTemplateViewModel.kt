package com.example.weatec.features.email_templates.presentation.edit_Email_template

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.utils.EmailValidator
import com.example.weatec.core.utils.PhoneValidator
import com.example.weatec.core.utils.ZipCodeValidator
import com.example.weatec.features.contacts.data.ContactInfo
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.email_templates.domain.use_case.DeleteEmailTemplateUseCase
import com.example.weatec.features.email_templates.domain.use_case.GetEmailTemplatesUseCase
import com.example.weatec.features.email_templates.domain.use_case.UpdateEmailTemplateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditEmailTemplateViewModel @Inject constructor(
    private val updateEmailTemplateUseCase: UpdateEmailTemplateUseCase,
) : ViewModel() {

    val showLoader = mutableStateOf(false)
    val selectedTemplate = mutableStateOf<EmailTemplate?>(null)


    private val _uiEvent = MutableSharedFlow<DefaultUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    val validateForm = mutableStateOf(false)

    var templateName = mutableStateOf("")
    var templateDescription = mutableStateOf("")
    var templateSubject = mutableStateOf("")
    var templateFrom = mutableStateOf("")
    var body = mutableStateOf("")

    var isPopulated = mutableStateOf(false)

    fun populate(template: EmailTemplate?) {
        if (template != null) {
            templateName.value = template.templateName ?: ""
            templateDescription.value = template.templateDescription ?: ""
            templateSubject.value = template.subject ?: ""
            body.value = template.body ?: ""
        }
        isPopulated.value = true
    }

    fun validateForm(template: EmailTemplate): EmailTemplate? {
        validateForm.value = true
        if ( templateName.value.isEmpty() ||
            templateDescription.value.isEmpty() ||
            templateSubject.value.isEmpty() ||
            body.value.isEmpty()
        ) {
            return null
        }
        validateForm.value = false
        return template.copy(
            templateName = templateName.value,
            templateDescription = templateDescription.value,
            subject = templateSubject.value,
            senderName = templateFrom.value,
            body = body.value
        )
    }

    fun save(template: EmailTemplate) {
        val obj = if(template.id != null) template.copy(_method = "PUT") else template
        viewModelScope.launch {
            _uiEvent.emit(DefaultUiEvent.Loading)
            updateEmailTemplateUseCase.invoke(obj).onSuccess {
                _uiEvent.emit(DefaultUiEvent.SuccessWithMessage("Email Template ${if(template.id != null) "updated" else "added"} successfully"))
            }.onFailure {
                _uiEvent.emit(DefaultUiEvent.Error(it.message ?: "Error Occurred"))
            }
        }
    }
}