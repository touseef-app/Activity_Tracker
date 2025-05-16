package com.example.weatec.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import nl.qrfit.qrfit.composeViews.Loader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppDropdown(
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    getLabel: (T) -> String,
//    selectedOption: String,
//    onOptionSelected: (String) -> Unit,
    label: String? = null,
    placeholder: String = "",
    height: Dp = dimensionResource(R.dimen.button_large_height),
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.tertiary,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    textStyle: TextStyle? = null,
    placeholderTextStyle: TextStyle? = null,
    isLoading: Boolean = false,
    showClearButton: Boolean = false,
    onClearDropDown: () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (label != null) {
            Text(
                label, style = TextStyle(
                    color = LocalColors.current.dialogColor,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            )
        }
        var expanded by remember { mutableStateOf(false) }
        val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown
        val focusManager = LocalFocusManager.current

        ExposedDropdownMenuBox(
            expanded = expanded, onExpandedChange = { expanded = !expanded }
        ) {

            AppTextField(
                value = selectedOption?.let(getLabel) ?: "",
                onValueChange = {},
                placeholder = placeholder,
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable),
                trailingIcon = {
                    Row(
                        modifier = Modifier.height(height.div(2f))
                    ) {
                        if (showClearButton) {
                            Icon(
//                                imageVector = Icons.Default.Close,
                                painterResource(R.drawable.ic_cross),
                                contentDescription = "Clear selection",
                                tint = borderColor,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clickable {
                                        onClearDropDown()
                                        expanded = false
                                        focusManager.clearFocus()
                                    }
                            )
                        }

                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = borderColor,
                            modifier = Modifier
                                .padding(end = 10.dp)
                        )
                    }
                },
                height = height,
                readOnly = true,
                borderColor = borderColor,
                backgroundColor = backgroundColor,
                textStyle = textStyle,
                placeholderTextStyle = placeholderTextStyle,
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                    focusManager.clearFocus()
                },
                containerColor = MaterialTheme.colorScheme.background
            ) {
                if (isLoading) {
                    DropdownMenuItem(
                        text = {
                            Row {
                                Text(
                                    stringResource(R.string.loading),
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Box(contentAlignment = Alignment.Center) {
                                    Loader()
                                }
                            }
                        },
                        onClick = {},
                        enabled = false
                    )
                } else {
                    options.forEach { option ->
                        DropdownMenuItem(text = { Text(getLabel(option)) }, onClick = {
                            onOptionSelected(option)
                            expanded = false
                            focusManager.clearFocus()
                        })
                    }
                    if (options.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No options available") },
                            onClick = {},
                            enabled = false
                        )
                    }
                }
            }
        }
    }
}