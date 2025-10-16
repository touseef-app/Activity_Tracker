package com.weatec.weatecportalv3.core.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.utils.Validator
import com.weatec.weatecportalv3.ui.theme.LocalColors
import kotlinx.coroutines.flow.Flow

@Composable
fun <T> FormDropdown(
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    getLabel: (T) -> String,
    placeholder: String = "",
    selectedOptionColor: Color? = null,
    modifier: Modifier = Modifier,
    label: String? = null,
    focusKey: String? = null,
    focusField: Flow<String>? = null,
    isLoading: Boolean = false,
    showClearButton: Boolean = false,
    onClearDropDown: () -> Unit = {},
    validator: Validator<T?>? = null,
    isFormSubmit: Boolean = false,
    isEnabled: (Boolean) = true,
    isLoadNextPage: Boolean = false,
    loadNextPage: () -> Unit = {},
) {
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(isFormSubmit) {
        if (isFormSubmit) {
            val result = validator?.validate(selectedOption)
            errorMessage = result?.errorMessage
        }
    }

    AppDropdown(
        isLoadNextPage = isLoadNextPage,
        loadNextPage= loadNextPage,
        options = options,
        selectedOption = selectedOption,
        onOptionSelected =
            {
                errorMessage = null
                onOptionSelected(it)
            },
        getLabel = getLabel,
        placeholder = placeholder,
        label = label,
        height = 40.dp,
        borderColor = if (!errorMessage.isNullOrEmpty()) MaterialTheme.colorScheme.error else LocalColors.current.textFieldHint,
        textStyle = TextStyle(
            fontSize = 12.sp,
            color = if (isEnabled) selectedOptionColor ?: MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) /*LocalColors.current.textFieldHint else LocalColors.current.textFieldHint.copy(alpha = 0.5f)*/
        ),
        placeholderTextStyle = TextStyle(
            fontSize = 12.sp
        ),
        focusKey = focusKey,
        focusField = focusField,
        modifier = modifier,
        showClearButton = showClearButton,
        onClearDropDown =
            {
                onClearDropDown()
                val result = validator?.validate(null)
                errorMessage = result?.errorMessage
            },
        isLoading = isLoading,
        errorMessage = errorMessage,
        isEnabled = isEnabled,
    )

}