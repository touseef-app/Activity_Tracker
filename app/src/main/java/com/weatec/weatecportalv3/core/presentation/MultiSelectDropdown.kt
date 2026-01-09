package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
import com.weatec.weatecportalv3.core.utils.Validator
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun <T> MultiSelectDropDown(
    options: List<T>,
    selectedOptions: List<T>,
    onOptionSelected: (T) -> Unit,
    onOptionRemoved: (T) -> Unit,
    isRemovable: ((T) -> Boolean)? = null,
    getLabel: (T) -> String,
    label: String? = null,
    placeholder: String = "",
    isLoading: Boolean = false,
    isEnabled: (Boolean) = true,
    minHeight: Dp = dimensionResource(R.dimen.button_large_height),
    cornerShape: Shape = RoundedCornerShape(dimensionResource(R.dimen.padding_8)),
    borderColor: Color = LocalColors.current.textFieldHint,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    modifier: Modifier = Modifier,
    validator: Validator<List<T>>? = null,
    isFormSubmit: Boolean = false,
) {

    val size = minHeight.div(2f)
    var expanded by remember { mutableStateOf(false) }
    val icon = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown
    val focusManager = LocalFocusManager.current
    val isDarkTheme = isSystemInDarkTheme()
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }


    LaunchedEffect(isFormSubmit) {
        if (isFormSubmit) {
            val result = validator?.validate(selectedOptions)
            errorMessage = result?.errorMessage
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
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            )
        }

        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
                .heightIn(min = minHeight)
                .fillMaxWidth()
                .background(backgroundColor, shape = cornerShape)
                .border(
                    width = 1.dp,
                    color = if (!errorMessage.isNullOrEmpty()) MaterialTheme.colorScheme.error else {
                        if (isEnabled) borderColor else borderColor.copy(alpha = 0.5f)
                    },
                    shape = cornerShape
                )
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded, onExpandedChange = { expanded = !expanded }) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryEditable, isEnabled)
                ) {
                    if (selectedOptions.isEmpty() && placeholder.isNotEmpty()) {
                        Box (
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            Placeholder(placeholder)
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.weight(1f)
                        ) {
                            selectedOptions.forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = getLabel(item),
                                            style = TextStyle(fontSize = 12.sp)
                                        )
                                        if (isRemovable?.invoke(item) ?: true) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_cross),
                                                contentDescription = "Remove",
                                                tint = LocalColors.current.textFieldHint,
                                                modifier = Modifier
                                                    .size(size)
                                                    .clickable {
                                                        expanded = false
                                                        onOptionRemoved(item)
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Icon(
                            icon,
                            contentDescription = "selection",
                            tint = if (isEnabled) borderColor else borderColor.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(size)
                            /*.clickable {
                                expanded = !expanded
                            }*/
                        )
                    }
                }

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
                        Box(modifier = Modifier.size(width = 250.dp, height = 200.dp)) {
                            LazyColumn {
                                items(options.size) { index ->
                                    DropdownMenuItem(
                                        text = { Text(getLabel(options[index])) },
                                        onClick = {
                                            expanded = false
                                            focusManager.clearFocus()
                                            onOptionSelected(options[index])
                                            errorMessage = null
                                        })
                                }
                            }
                        }
                    }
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

@Composable
private fun Placeholder(
    placeholder: String = "",
    placeholderTextStyle: TextStyle? = null,
) {
    Text(
        text = placeholder,
        style = TextStyle(
            fontFamily = primaryFontFamily,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        ).merge(placeholderTextStyle),
    )
}
