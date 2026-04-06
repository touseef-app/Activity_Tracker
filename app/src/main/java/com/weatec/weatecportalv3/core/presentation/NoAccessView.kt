package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily

@Composable
fun NoAccessView(message: String = "The page you're trying to view has restricted access", onBack: (() -> Unit)? = null) {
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
                message,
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