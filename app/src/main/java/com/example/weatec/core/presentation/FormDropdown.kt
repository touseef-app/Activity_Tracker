package com.example.weatec.core.presentation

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
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    label: String? = null,
) {

    AppDropdown(
        options = options,
        selectedOption = selectedOption,
        onOptionSelected = onOptionSelected,
        placeholder = placeholder,
        label = label,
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