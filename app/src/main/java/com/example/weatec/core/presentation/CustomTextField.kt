package com.example.weatec.core.presentation

import android.R.attr.enabled
import android.R.attr.label
import android.R.attr.singleLine
import android.R.attr.textStyle
import android.R.attr.value
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import androidx.compose.material3.Text

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    onSearchClicked: () -> Unit = {},
    modifier: Modifier = Modifier,
    leadingIcon: Painter? = null,
    trailingIcon: Painter? = null,
    placeholder: String = "",
    isEnabled: (Boolean) = true,
    readOnly: (Boolean) = false,
    height: Dp = 40.dp,
    cornerShape: Shape = RoundedCornerShape(20.dp),
    color: Color = Color.White,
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
        Row(
            modifier = Modifier
                .height(height)
                .border(
                    0.5.dp,
                    color,
                    cornerShape
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    painter = leadingIcon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier
                        .padding(start = 10.dp)
                )
            }
            BasicTextField(
                modifier = Modifier
                    .weight(1f)
//                .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                value = value,
                onValueChange = onValueChange,
                enabled = isEnabled,
                readOnly = readOnly,
                textStyle = TextStyle(
                    color = color,
                    fontSize = 14.sp,
                    fontFamily = primaryFontFamily,
                ),
                cursorBrush = SolidColor(color),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = TextStyle(
                                fontFamily = primaryFontFamily,
                                fontSize = 14.sp,
                                color = color.copy(alpha = 0.7f),
                            ),
                        )
                    }
                    innerTextField()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = { onSearchClicked() }),
                singleLine = true
            )
            if (trailingIcon != null) {
                Icon(
                    painter = trailingIcon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier
                        .padding(end = 10.dp)
                )
            }
        }
    }
}