package com.example.weatec.core.presentation

import android.R.attr.label
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownOptionPicker(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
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

        ExposedDropdownMenuBox(
            expanded = expanded, onExpandedChange = { expanded = !expanded }
        ) {

            CustomTextField(
                value = selectedOption,
                onValueChange = {},
                placeholder = stringResource(id = R.string.select_placeholder),
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable),
                trailingIcon = painterResource(id = R.drawable.drop_down),
                readOnly = true,
                color = color
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = Color.White
            ) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = {
                        onOptionSelected(option)
                        expanded = false
                    })
                }
            }
        }
    }
}