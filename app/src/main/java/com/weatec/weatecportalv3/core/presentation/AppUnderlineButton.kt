package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppUnderlineButton(
    text: String,
    style: TextStyle = TextStyle(),
    onClick: () -> Unit,
) {
    AppTextButton(
        modifier = Modifier.height(25.dp),
        text = text,
        contentPadding = PaddingValues(0.dp),
        textStyle = MaterialTheme.typography.bodySmall.copy(
            textDecoration = TextDecoration.Underline,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        ).merge(style),
        onClick = onClick
    )
}