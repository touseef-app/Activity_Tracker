package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.component.AppTextField

@Composable
fun FormTextField(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: (Boolean) = true,
    isPassword: Boolean = false,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        height = 30.dp,
        borderColor = Color(0xFF717171),
        textStyle = TextStyle(
            fontSize = 10.sp
        ),
        placeholderTextStyle = TextStyle(
            fontSize = 10.sp
        ),
        modifier = modifier,
        isEnabled = isEnabled,
        isPassword = isPassword
    )

}