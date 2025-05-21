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
import com.example.weatec.ui.theme.DeepAquaBg
import com.example.weatec.ui.theme.DeepAquaText
import com.example.weatec.ui.theme.GreenBg
import com.example.weatec.ui.theme.GreenText
import com.example.weatec.ui.theme.GreyBg
import com.example.weatec.ui.theme.GreyText
import com.example.weatec.ui.theme.OrangeBg
import com.example.weatec.ui.theme.OrangeText
import com.example.weatec.ui.theme.PurpleBg
import com.example.weatec.ui.theme.PurpleText
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily


enum class ColorType(val text: Color, val fill: Color) {
    Green(Color(0xFF28C76F),
        Color(0x3328C76F)),
    Orange(Color(0xFFFF9F43),
        Color(0x33FF9F43)),
    Blue(Color(0xFF00CFE8),
        Color(0x3300CFE8)),
    Purple(Color(0xFF7367F0),
        Color(0x337367F0)),
    Gray(Color(0xFFa8aaae),
        Color(0x61CCCCCC))
}
enum class UserTypeColor(val id: Int, val label: String, val bgColor: Color, val textColor: Color) {
    ADMIN(1, "Admin", bgColor = GreenBg, textColor = GreenText),
    APP_REVIEWER(2, "App Reviewer", bgColor = PurpleBg, textColor = PurpleText),
    DEACON(3, "Deacon", bgColor = GreyBg, textColor = GreyText),
    INITIAL_REVIEW(4, "Initial Reviewer", bgColor = GreyBg, textColor = GreyText),
    USER(5, "USER", bgColor = DeepAquaBg, textColor = DeepAquaText),
    USER_NOT_BILLABLE(6, "User Not Billable", bgColor = GreyBg, textColor = GreyText),
    WMRC(7, "WMRC", bgColor = OrangeBg, textColor = OrangeText),
    WMRC_W_APP_REVIEW(8, "WMRC W APP REVIEW", bgColor = OrangeBg, textColor = OrangeText),
    UNKNOWN(-1, "Unknown", Color.Black, Color.White);

    companion object {
        operator fun invoke(id: Int) = entries.find { it.id == id } ?: UNKNOWN
    }
}

@Composable
fun ColoredLabel(text: String, textColor: Color, bgColor: Color) {
    Box(
        modifier = Modifier
//            .width(75.dp)
            .height(25.dp)
            .background(
                color = bgColor,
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
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                color = textColor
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
        ColoredLabel("ADMIN", GreenText, GreenBg)
    }
}