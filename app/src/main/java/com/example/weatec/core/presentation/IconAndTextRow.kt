package com.example.weatec.core.presentation

import android.R.attr.end
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.ui.theme.GreenBg
import com.example.weatec.ui.theme.GreenText
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily
import kotlin.String

@Composable
fun IconAndTextRow(
    modifier: Modifier = Modifier.fillMaxWidth(),
    text: String,
    icon: Painter?,
    rightView: (@Composable () -> Unit)? = null,
    textStyle: TextStyle? = null,
    maxLines: Int = Int.MAX_VALUE,
    tint: Color = MaterialTheme.colorScheme.primary,
    border: SideBorder = SideBorder.NONE

) {
    val lineColor = LocalColors.current.horizontalDivider
    val finalModifier = if (border != SideBorder.NONE) {
        modifier
            .drawBorder(border, lineColor)
        //.padding(vertical = 10.dp)
    } else {
        modifier//.padding(vertical = 10.dp)
    }
    Row(
        modifier = finalModifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
//        IconWithText(
//            text = text, icon = icon, textStyle = textStyle, tint = tint
//        )

        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = "Drawer",
                    tint = tint,
                    modifier = Modifier
                        .width(15.dp)
                        .height(15.dp)

                )
            }
            if (!text.isEmpty()) {
                Text(
                    text,
//                    style = MaterialTheme.typography.labelSmall
                    style = TextStyle(
                        fontFamily = primaryFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    ).merge(textStyle),
                    modifier = Modifier.padding(top = 1.5.dp),
                    maxLines = maxLines,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (rightView != null) {
            rightView()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            IconAndTextRow(
                text = "40 Sportsman Lane Velit qui veli",
                icon = painterResource(R.drawable.ic_email),
                border = SideBorder.BOTTOM,
            )

            IconAndTextRow(
                text = "40 Sportsman Lane Velit qui veli",
                icon = painterResource(R.drawable.ic_email),
                rightView = {
                    ColoredLabel("Admin", GreenText, GreenBg)
                })

            IconAndTextRow(
                text = "40 Sportsman Lane\nVelit qui velit sun\nAL, 54535",
                icon = painterResource(R.drawable.ic_email),
                border = SideBorder.TOP,
            )
        }
    }
}