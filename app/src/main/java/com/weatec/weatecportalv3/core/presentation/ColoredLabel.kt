package com.weatec.weatecportalv3.core.presentation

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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.ui.theme.DeepAquaBg
import com.weatec.weatecportalv3.ui.theme.DeepAquaText
import com.weatec.weatecportalv3.ui.theme.GreenBg
import com.weatec.weatecportalv3.ui.theme.GreenText
import com.weatec.weatecportalv3.ui.theme.GreyBg
import com.weatec.weatecportalv3.ui.theme.GreyText
import com.weatec.weatecportalv3.ui.theme.Neutral0
import com.weatec.weatecportalv3.ui.theme.Neutral100
import com.weatec.weatecportalv3.ui.theme.OrangeBg
import com.weatec.weatecportalv3.ui.theme.OrangeText
import com.weatec.weatecportalv3.ui.theme.PurpleBg
import com.weatec.weatecportalv3.ui.theme.PurpleText
import com.weatec.weatecportalv3.ui.theme.RedBg
import com.weatec.weatecportalv3.ui.theme.RedText
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily


enum class ColorType(val text: Color, val fill: Color) {
    Green(GreenText, GreenBg),
    Purple(PurpleText, PurpleBg),
    Gray(GreyText, GreyBg),
    Aqua(DeepAquaText, DeepAquaBg),
    Orange(OrangeText, OrangeBg),
    Red(RedText, RedBg),
    UnknownColor(Neutral0, Neutral100)
}

@Composable
fun ColoredLabel(text: String, type: ColorType, fontSize: TextUnit = 10.sp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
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
                fontSize = fontSize,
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
        ColoredLabel("ADMIN", ColorType.Green)
    }
}