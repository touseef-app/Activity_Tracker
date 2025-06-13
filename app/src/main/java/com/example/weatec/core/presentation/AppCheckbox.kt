package com.example.weatec.core.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun AppCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    label: String = "",
    colors: CheckboxColors = CheckboxDefaults.colors(
        checkedColor = MaterialTheme.colorScheme.primary,
        uncheckedColor = MaterialTheme.colorScheme.primary,
    ),
    labelStyle: TextStyle? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 20.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(size)) {
            Checkbox(
                modifier = Modifier
                    .scale(size.div(20.dp))
                    .matchParentSize()
                    .padding(0.dp),
                enabled = enabled,
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = colors
            )
        }
        Text(
            modifier = if (enabled) Modifier.clickable(onClick = { onCheckedChange?.invoke(!checked) }) else Modifier,
            text = label,
            style = TextStyle(
                fontFamily = primaryFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (!enabled) colors.disabledUncheckedBorderColor else colors.checkedBoxColor
            ).merge(labelStyle)
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun Preview() {
    WeatecTheme {
        var checked by remember { mutableStateOf(false) }
        Column {
            AppCheckbox(checked, onCheckedChange = { checked = it }, "Auto Device Billing")
            AppCheckbox(
                checked,
                onCheckedChange = { checked = it },
                "Auto Device Billing",
                size = 10.dp
            )
        }
    }
}