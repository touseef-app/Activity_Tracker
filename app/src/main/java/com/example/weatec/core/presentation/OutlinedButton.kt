package com.example.weatec.core.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun OutlinedButton(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(),
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick,
        modifier = modifier
            .then(Modifier.height(50.dp)),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
    ) {
        Text(
            text,
            style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            ).merge(style)
        )
    }
}