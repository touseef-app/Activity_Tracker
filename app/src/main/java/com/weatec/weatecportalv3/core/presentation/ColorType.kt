package com.weatec.weatecportalv3.core.presentation

import androidx.compose.ui.graphics.Color
import com.weatec.weatecportalv3.ui.theme.*
import kotlinx.serialization.Serializable

@Serializable
enum class ColorType(val text: Color, val fill: Color) {
    Green(GreenText, GreenBg),
    Purple(PurpleText, PurpleBg),
    Gray(GreyText, GreyBg),
    Aqua(DeepAquaText, DeepAquaBg),
    Orange(OrangeText, OrangeBg),
    Red(RedText, RedBg),
    UnknownColor(Neutral0, Neutral100)
}