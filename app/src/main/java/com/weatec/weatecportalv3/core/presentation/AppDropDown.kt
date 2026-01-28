package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun <T> AppDropdown(
    options: List<T>,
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
    focusKey: String? = null,
    focusField: Flow<String>? = null,
    showClearButton: Boolean = false,
    onClearDropDown: () -> Unit = {},
    limitDropDownSize: Boolean = true,
    isEnabled: (Boolean) = true,
    isLoadNextPage: Boolean = false,
    loadNextPage: () -> Unit = {},
) {


    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    LaunchedEffect(errorMessage) {
        focusField?.collectLatest { key ->
            if (key == focusKey && !errorMessage.isNullOrEmpty()) {
                bringIntoViewRequester.bringIntoView()
            }
        }
    }
    val isDarkTheme = isSystemInDarkTheme()
    val size = height.div(2f)
    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    LaunchedEffect(expanded) {
        if (expanded) {
            val index = options.indexOf(selectedOption).coerceAtLeast(0)
            listState.scrollToItem(index)
        }
    }

    Column(
        modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (label != null) {
            Text(
                label, style = TextStyle(
                    color = if (isEnabled) LocalColors.current.dialogColor else LocalColors.current.dialogColor.copy(alpha = 0.5f),
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp
                ), modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester)
            )
        }

        Box(
            contentAlignment = Alignment.CenterEnd
            , modifier = if(label != null) Modifier else Modifier.bringIntoViewRequester(bringIntoViewRequester),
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
                                tint = if (isEnabled) borderColor else borderColor.copy(alpha = 0.5f),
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
                    expanded = expanded, onDismissRequest = {
                        expanded = false
                        focusManager.clearFocus()
                    }, containerColor = if (isDarkTheme) MenuDefaults.containerColor else MaterialTheme.colorScheme.background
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
                                height = if (options.size > 4 && limitDropDownSize) 200.dp else 50.dp.times(
                                    options.size
                                )
                            )
                        ) {
                            LaunchedEffect(listState, options,isLoadNextPage) {
                                snapshotFlow {
                                    listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                                }
                                    .distinctUntilChanged()
                                    .collect { index ->
                                        if (index == options.lastIndex && !isLoadNextPage) {
                                            loadNextPage.invoke()
                                        }
                                    }
                            }

                            LazyColumn(state = listState) {
                                items(options.size) { index ->
                                    val isSelected = options[index] == selectedOption
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                getLabel(options[index]),
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else LocalContentColor.current
                                            )
                                        },
                                        onClick = {
                                            onOptionSelected(options[index])
                                            expanded = false
                                            focusManager.clearFocus()
                                        })
                                }
                            }
                        }
                    }
                }
            }

                Row {
                    if (isLoadNextPage) {
                        Loader(
                            modifier = Modifier.size(size)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    if (showClearButton) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = "Clear selection",
                            tint = if (isEnabled) borderColor else borderColor.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(size)
                                .clickable(enabled = isEnabled) {
                                    onClearDropDown()
                                    expanded = false
                                    focusManager.clearFocus()
                                })
                    }
                    Spacer(modifier = Modifier.width(size.plus(8.dp)))
                }
        }
        if (!errorMessage.isNullOrEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontFamily = primaryFontFamily,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {

    WeatecTheme {
        Column {
            AppDropdown<String>(
                options = listOf("asd", "sD"),
                selectedOption = "asd",
                onOptionSelected = { },
                getLabel = { it },
                showClearButton = true,
                errorMessage = null
            )
            AppDropdown<String>(
                options = listOf("asd", "sD"),
                selectedOption = "asd",
                onOptionSelected = { },
                getLabel = { it },
                showClearButton = true,
                errorMessage = null,
                isEnabled = false
            )
        }
    }

}