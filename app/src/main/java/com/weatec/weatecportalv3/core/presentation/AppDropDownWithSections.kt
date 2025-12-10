package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppDropDownWithSections(
    options: Map<String, List<T>>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    getLabel: (T) -> String,
    errorMessage: String? = null,
    label: String? = null,
    placeholder: String = "",
    height: Dp = dimensionResource(R.dimen.button_large_height),
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.onSurface,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    textStyle: TextStyle? = null,
    placeholderTextStyle: TextStyle? = null,
    isLoading: Boolean = false,
    showClearButton: Boolean = false,
    onClearDropDown: () -> Unit = {},
    isEnabled: (Boolean) = true,
) {

    val isDarkTheme = isSystemInDarkTheme()
    val size = height.div(2f)
    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    LaunchedEffect(selectedOption, expanded) {
        if (expanded && selectedOption != null) {
            val index = calculateItemIndex(options, selectedOption)
            if (index != null) {
                listState.scrollToItem(index)
            }
        }
    }

    Column(
        modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)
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

        Box(
            contentAlignment = Alignment.CenterEnd
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded, onExpandedChange = { expanded = !expanded }) {

                AppTextField(
                    value = selectedOption?.let(getLabel) ?: "",
                    onValueChange = {},
                    placeholder = placeholder,
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, isEnabled),
                    trailingIcon = {
                        Row(
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = borderColor,
                                modifier = Modifier.size(size)
                            )
                        }
                    },
                    height = height,
                    readOnly = true,
                    borderColor = borderColor,
                    backgroundColor = backgroundColor,
                    textStyle = textStyle,
                    placeholderTextStyle = placeholderTextStyle,
                    isEnabled = isEnabled
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                        focusManager.clearFocus()
                    },
                    containerColor = if (isDarkTheme) MenuDefaults.containerColor else MaterialTheme.colorScheme.background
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
                            }, onClick = {}, enabled = false
                        )
                    } else if (options.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No options available") },
                            onClick = {},
                            enabled = false
                        )
                    } else {
                        Box(
                            modifier = Modifier.size(
                                width = 250.dp,
                                height = 300.dp
                            )
                        ) {
                            LazyColumn(
                                state = listState
                            ) {
                                options.forEach {

                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(MenuDefaults.DropdownMenuItemContentPadding),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                it.key,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = LocalColors.current.textFieldHint,
                                                    fontSize = 10.sp
                                                ),
                                            )
                                            Text(
                                                "${it.value.size}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = LocalColors.current.textFieldHint,
                                                    fontSize = 10.sp
                                                ),
                                            )
                                        }
                                    }

                                    items(it.value.size) { index ->
                                        val isSelected = it.value[index] == selectedOption
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    getLabel(it.value[index]),
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else LocalContentColor.current
                                                )
                                            },
                                            onClick = {
                                                onOptionSelected(it.value[index])
                                                expanded = false
                                                focusManager.clearFocus()
                                            })
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showClearButton) {
                Row {
                    Icon(
                        painterResource(R.drawable.ic_cross),
                        contentDescription = "Clear selection",
                        tint = borderColor,
                        modifier = Modifier
                            .size(size)
                            .clickable {
                                onClearDropDown()
                                expanded = false
                                focusManager.clearFocus()
                            })
                    Spacer(modifier = Modifier.width(size.plus(8.dp)))
                }
            }
        }
        if (!errorMessage.isNullOrEmpty()) {
            Text(
                text = errorMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
            )
        }
    }
}

fun <T> calculateItemIndex(
    options: Map<String, List<T>>,
    selected: T
): Int? {
    var index = 0

    options.forEach { (_, list) ->
        index += 1 // header row

        list.forEachIndexed { i, item ->
            if (item == selected) {
                return index + i
            }
        }

        index += list.size
    }

    return null // not found
}