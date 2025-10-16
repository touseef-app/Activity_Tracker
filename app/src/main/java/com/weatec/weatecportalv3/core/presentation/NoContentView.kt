package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun NoContentView(
    text: String,
    icon: Painter?,
    textStyle: TextStyle? = null,
    actionTitle: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier:  Modifier =  Modifier.fillMaxSize(),
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            Text(
                text,
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ).merge(textStyle)
            )
            if (actionTitle != null) {
                AppTextButton(text = actionTitle) {
                    onRetry?.invoke()
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        NoContentView(
            "No Devices found",
            icon = painterResource(R.drawable.tab_devices),
            onRetry = {})
    }
}