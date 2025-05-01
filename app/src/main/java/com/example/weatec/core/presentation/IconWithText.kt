package com.example.weatec.core.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun IconWithText(text: String, icon: Painter) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = "Drawer",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .width(15.dp)
                .height(15.dp)

        )
        Text(
            text, style = TextStyle(
                fontFamily = primaryFontFamily,
                fontSize = 10.sp,
            )
        )
    }
}