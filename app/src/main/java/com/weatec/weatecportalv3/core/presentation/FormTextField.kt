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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.core.utils.Validator
import com.weatec.weatecportalv3.ui.theme.LocalColors
import kotlinx.coroutines.flow.Flow

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    multiLine: (Boolean) = false,
    focusKey: String? = null,
    focusField: Flow<String>? = null,
    height: Dp = 40.dp,
    isEnabled: (Boolean) = true,
    isPassword: Boolean = false,
    errorMsg: String? = null,
    onFocusLost: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    label: String? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    validator: Validator<String>? = null,
    isFormSubmit: Boolean = false,
    keyboardAction: ImeAction = ImeAction.Done,
    textColor: Color? = null,
    staticErrorMessage : String? = null
) {

    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

//    val color = textColor ?: LocalColors.current.textFieldHint
    val color = textColor ?: MaterialTheme.colorScheme.onSurface

    LaunchedEffect(isFormSubmit) {
        if (isFormSubmit) {
            val result = validator?.validate(value)
            errorMessage = result?.errorMessage
        }
    }
    LaunchedEffect(errorMsg) {
            errorMessage = errorMsg
    }

    AppTextField(
        value = value,
        onValueChange = {
            val limited = if (validator?.maxLength != null) {
                it.take(validator.maxLength!!)
            } else {
                it
            }
            onValueChange(limited)
            val result = validator?.validate(limited)
            errorMessage = result?.errorMessage
        },
        placeholder = placeholder,
        label = label,
        multiLine = multiLine,
        height = height,
        borderColor = LocalColors.current.textFieldHint,
        textStyle = TextStyle(
            fontSize = 12.sp,
            color = if (isEnabled) color else color.copy(
                alpha = 0.5f
            )
        ),
        placeholderTextStyle = TextStyle(
            fontSize = 12.sp
        ),
        modifier = modifier,
        focusField = focusField,
        focusKey = focusKey,
        onFocusLost = onFocusLost,
        isEnabled = isEnabled,
        isPassword = isPassword,
        trailingIcon = trailingIcon,
        keyboardType = keyboardType,
        errorMessage = staticErrorMessage ?: errorMessage,
        visualTransformation = visualTransformation,
        keyboardAction = keyboardAction
    )

}