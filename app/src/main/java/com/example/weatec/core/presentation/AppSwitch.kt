package com.example.weatec.core.presentation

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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    label: String = "",
    colors: SwitchColors = SwitchDefaults.colors(
        uncheckedThumbColor = LocalColors.current.textFieldHint,
        uncheckedBorderColor = LocalColors.current.textFieldHint,
        uncheckedTrackColor = Color.Transparent,
        checkedThumbColor = Color.White
    ),
    labelStyle: TextStyle? = null
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
//        Box(modifier = Modifier.size(20.dp)) {
            Switch(
                modifier = Modifier.scale(0.6f),
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = colors
            )
//        }
        Text(
            text = label,
            style = TextStyle(
                fontFamily = primaryFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = LocalColors.current.textFieldHint
            ).merge(labelStyle)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    WeatecTheme {
        var checked by remember { mutableStateOf(true) }
        Column {
            AppSwitch(checked, onCheckedChange = { checked = it }, "Auto Device Billing")
            AppSwitch(false, onCheckedChange = { checked = it }, "Auto Device Billing")
        }
    }
}