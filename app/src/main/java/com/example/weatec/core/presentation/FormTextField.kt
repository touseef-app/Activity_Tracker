package com.example.weatec.core.presentation

import android.R.attr.label
import android.R.attr.value
import android.util.Log
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.core.utils.Validator
import com.example.weatec.ui.theme.LocalColors

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    isEnabled: (Boolean) = true,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    label: String? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    validator: Validator<String>? = null,
    isFormSubmit: Boolean = false,
) {

    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(isFormSubmit) {
        if (isFormSubmit) {
            val result = validator?.validate(value)
            errorMessage = result?.errorMessage
        }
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
        height = 40.dp,
        borderColor = LocalColors.current.textFieldHint,
        textStyle = TextStyle(
            fontSize = 12.sp,
            color = LocalColors.current.textFieldHint
        ),
        placeholderTextStyle = TextStyle(
            fontSize = 12.sp
        ),
        modifier = modifier,
        isEnabled = isEnabled,
        isPassword = isPassword,
        trailingIcon = trailingIcon,
        keyboardType = keyboardType,
        errorMessage = errorMessage,
        visualTransformation = visualTransformation
    )

}

@Composable
fun TextFieldWithValidation(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    isEnabled: (Boolean) = true,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    label: String? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    validationRule: (String) -> String?,
    isFormSubmit: Boolean = false,
) {
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(isFormSubmit) {
        if(isFormSubmit){
            errorMessage = validationRule(value)
        }
    }

    AppTextField(
        value = value,
        onValueChange = {
            onValueChange(it)
            errorMessage = validationRule(it)
                        },
        placeholder = placeholder,
        label = label,
        height = 40.dp,
        borderColor = LocalColors.current.textFieldHint,
        textStyle = TextStyle(
            fontSize = 12.sp,
            color = LocalColors.current.textFieldHint
        ),
        placeholderTextStyle = TextStyle(
            fontSize = 12.sp
        ),
        modifier = modifier,
        isEnabled = isEnabled,
        isPassword = isPassword,
        trailingIcon = trailingIcon,
        keyboardType = keyboardType,
        errorMessage = errorMessage
    )

}