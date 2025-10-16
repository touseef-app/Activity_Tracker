package com.weatec.weatecportalv3.core.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.utils.Validator
import com.weatec.weatecportalv3.ui.theme.LocalColors

@Composable
fun <T> FormDropdownWithSections(
    options: Map<String, List<T>>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    getLabel: (T) -> String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    label: String? = null,
    isLoading: Boolean = false,
    showClearButton: Boolean = false,
    onClearDropDown: () -> Unit = {},
    validator: Validator<T?>? = null,
    isFormSubmit: Boolean = false,
    isEnabled: (Boolean) = true,
) {
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(isFormSubmit) {
        if (isFormSubmit) {
            val result = validator?.validate(selectedOption)
            errorMessage = result?.errorMessage
        }
    }

    AppDropDownWithSections(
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
            color = if (isEnabled) LocalColors.current.textFieldHint else LocalColors.current.textFieldHint.copy(alpha = 0.5f)
        ),
        placeholderTextStyle = TextStyle(
            fontSize = 12.sp
        ),
        modifier = modifier,
        showClearButton = showClearButton,
        onClearDropDown = onClearDropDown,
        isLoading = isLoading,
        errorMessage = errorMessage,
        isEnabled = isEnabled
    )

}