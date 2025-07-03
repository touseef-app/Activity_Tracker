package com.example.weatec.core.presentation

import android.R.attr.text
import android.R.attr.textStyle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun NoAccessView(onBack: (() -> Unit)? = null) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painterResource(R.drawable.ic_access_denied),
                contentDescription = null,
                modifier = Modifier.size(80.dp),
//                tint = Color(15, 44, 76)
            )

            Text(
                "Access Denied",
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
//                    color = Color(15, 44, 76)
                )
            )
            Text(
                "The page you're trying to view has restricted access",
                style = TextStyle(
                    fontFamily = primaryFontFamily,
                    fontSize = 12.sp,
//                    color = Color(15, 44, 76)
                )
            )
//            if (actionTitle != null) {
//                AppTextButton(text = actionTitle) {
//                    onRetry?.invoke()
//                }
//            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {
    WeatecTheme {
        NoAccessView()
    }
}