package com.example.weatec.core.presentation

import android.R.attr.height
import android.R.attr.textStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.features.devices.data.DropdownItem
import com.example.weatec.ui.theme.LocalColors
import okio.`-DeprecatedOkio`.source
import kotlin.collections.find
import kotlin.collections.map

@Composable
fun <T> FormDropdown(
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    getLabel: (T) -> String,
//    options: List<DropdownItem>,
//    selectedOption: String,
//    onOptionSelected: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    label: String? = null,
    isLoading: Boolean = false,
    showClearButton: Boolean = false,
    onClearDropDown: () -> Unit = {},
) {
//    val selectedItem = options.find { it.value == selectedOption }
    AppDropdown(
        options = options,
        selectedOption = selectedOption,
        onOptionSelected = onOptionSelected,
        getLabel = getLabel,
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
        showClearButton = showClearButton,
        onClearDropDown = onClearDropDown,
        isLoading = isLoading
    )

}