package com.example.weatec.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize

@Composable
fun AppDropDown(
    modifier: Modifier = Modifier,
    list: List<String> = listOf(),
    placeholderText: String,
    selectedOption: String,
    callBack: (String) -> Unit?,
    colors: TextFieldColors = TextFieldDefaults.colors(
        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
        unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface,
        cursorColor = Color.Black,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface,
        disabledTextColor = MaterialTheme.colorScheme.tertiary,
        disabledIndicatorColor = MaterialTheme.colorScheme.onSurface,
    ),
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        textAlign = TextAlign.Start,
        color = MaterialTheme.colorScheme.tertiary,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    ),
    hintTextStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        textAlign = TextAlign.Start,
        color = MaterialTheme.colorScheme.onSurface,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )
) {

    var mExpanded by remember { mutableStateOf(false) }

    var mTextFieldSize by remember { mutableStateOf(Size.Zero) }

    val icon = if (mExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown

    Column(
        modifier = modifier
    ) {
        OutlinedTextField(
            enabled = false,
            colors = colors,
            shape = RoundedCornerShape(50.dp),
            placeholder = { Text(placeholderText, style = hintTextStyle) },
            value = selectedOption,
            textStyle = textStyle,
            onValueChange = { callBack(it) },
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    mTextFieldSize = coordinates.size.toSize()
                },
            trailingIcon = {
                Icon(
                    icon,
                    "contentDescription",
                    Modifier.clickable { mExpanded = !mExpanded },
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        )

        DropdownMenu(
            expanded = mExpanded,
            onDismissRequest = { mExpanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .width(with(LocalDensity.current) { mTextFieldSize.width.toDp() })
        ) {
            list.forEach { label ->
                DropdownMenuItem(
                    text = { Text(text = label, style = textStyle) },
                    onClick = {
                        callBack(label)
                        mExpanded = false
                    })
            }
        }
    }
}

