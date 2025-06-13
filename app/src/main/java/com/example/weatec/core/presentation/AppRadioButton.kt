package com.example.weatec.core.presentation

import android.R.attr.text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun AppRadioButton(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    label: String = "",
    colors: RadioButtonColors = RadioButtonDefaults.colors(
        selectedColor = MaterialTheme.colorScheme.primary,
        unselectedColor = MaterialTheme.colorScheme.primary,
    ),
    labelStyle: TextStyle? = null,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(20.dp)) {
            RadioButton(
                modifier = Modifier.scale(0.8f),
                selected = checked,
                onClick = { onCheckedChange?.invoke(!checked) },
                enabled = isEnabled
            )
        }
        Text(
            text = label,
            style = TextStyle(
                fontFamily = primaryFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
//                color = if (!enabled) colors.disabledUncheckedBorderColor else colors.checkedBoxColor
            ).merge(labelStyle)
        )
    }
}