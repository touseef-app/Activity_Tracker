package com.example.weatec.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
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
        keyboardType = keyboardType
    )

}