package com.example.weatec.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily


enum class ColorType(val text: Color, val fill: Color) {
    Green(Color(0xFF28C76F),Color(0x3328C76F)),
    Orange(Color(0xFFFF9F43),Color(0x33FF9F43)),
    Blue(Color(0xFF00CFE8),Color(0x3300CFE8)),
    Purple(Color(0xFF7367F0),Color(0x337367F0)),
    Gray(Color(0xFFa8aaae),Color(0x61CCCCCC))
}

@Composable
fun ColoredLabel(text: String, type: ColorType) {
    Box(
        modifier = Modifier
//            .width(75.dp)
            .height(25.dp)
            .background(
                color = type.fill,
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center

    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp),
            style = TextStyle(
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = type.text
            )
        )
    }
//    Button(
//        "Add User",
//        modifier = Modifier
//            .height(30.dp)
//            .background(MaterialTheme.colorScheme.secondaryContainer),
////        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
//        shape = RoundedCornerShape(10.dp),
//        style = TextStyle(
//            fontSize = 14.sp
//        )
//    ) {
//
//    }
}

@Preview(showBackground = true)
@Composable
private fun NavBarPreview() {
    WeatecTheme {
        ColoredLabel("ADMIN",ColorType.Green)
    }
}