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

@Composable
fun FormDropdown(
    options: List<DropdownItem>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val selectedItem = options.find { it.value == selectedOption }
    AppDropdown(
        options = options.map { it.label },
        selectedOption = selectedItem?.label ?:"",
        onOptionSelected = { selected ->
            val item = options.find { it.label == selected }
            if (item != null) onOptionSelected(item.value)
        },
        getLabel = { it },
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
        onClearDropDown = {}
    )

}