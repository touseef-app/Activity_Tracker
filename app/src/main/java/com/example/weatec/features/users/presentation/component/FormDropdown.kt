package com.example.weatec.features.users.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.component.AppDropdown

@Composable
fun FormDropdown(
    options: List<String>,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {

    AppDropdown(
        options = options,
        selectedOption = value,
        onOptionSelected = onValueChange,
        placeholder = placeholder,
        height = 30.dp,
        borderColor = Color(0xFF717171),
        textStyle = TextStyle(
            fontSize = 10.sp
        ),
        placeholderTextStyle = TextStyle(
            fontSize = 10.sp
        ),
        modifier = modifier
    )

}