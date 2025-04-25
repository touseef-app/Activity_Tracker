package com.example.weatec.core.presentation

import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSearchClicked: () -> Unit = {},
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Search,
    placeholder: String = "Search User...",
    isEnabled: (Boolean) = true,
    height: Dp = 40.dp,
    cornerShape: Shape = RoundedCornerShape(20.dp),
    color: Color = Color.White,
) {
    Row(
        modifier = modifier
            .height(height)
            .border(
                0.5.dp,
                color,
                cornerShape
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(start = 8.dp)
        )
        BasicTextField(
            modifier = modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            value = value,
            onValueChange = onValueChange,
            enabled = isEnabled,
            textStyle = TextStyle(
                color = color,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = primaryFontFamily,
            ),
            cursorBrush = SolidColor(Color.White),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.7f),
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
    }
}