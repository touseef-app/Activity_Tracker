package com.example.weatec.core.presentation

import android.R.attr.top
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatec.R
import com.example.weatec.features.users.presentation.component.IconAndTextRow
import com.example.weatec.ui.theme.WeatecTheme
import com.example.weatec.ui.theme.primaryFontFamily

@Composable
fun IconWithText(
    text: String,
    icon: Painter?,
    textStyle: TextStyle? = null,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = "Drawer",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .width(15.dp)
                    .height(15.dp)

            )
        }
        Text(
            text,
            style =
//                TextStyle(
//                fontFamily = primaryFontFamily,
//                fontSize = 10.sp,
//            )
                MaterialTheme.typography.labelSmall
                .merge(textStyle),
            modifier = Modifier.padding(top = 1.5.dp)
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            IconWithText(
                "40 Sportsman Lane Velit qui veli",
                painterResource(R.drawable.ic_email),
            )

            IconWithText(
                "40 Sportsman Lane Velit qui veli",
                null,
            )

            IconWithText(
                "40 Sportsman Lane\nVelit qui velit sun\nAL, 54535",
                painterResource(R.drawable.ic_email),
            )
        }
    }
}