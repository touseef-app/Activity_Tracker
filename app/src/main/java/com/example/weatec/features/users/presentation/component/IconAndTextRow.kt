package com.example.weatec.features.users.presentation.component

import android.icu.text.AlphabeticIndex
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.R
import com.example.weatec.core.presentation.ColorType
import com.example.weatec.core.presentation.ColoredLabel
import com.example.weatec.core.presentation.IconWithText
import com.example.weatec.features.users.presentation.AssignContactScreen.AssignContactScreen
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun IconAndTextRow(
    modifier: Modifier = Modifier,
    text: String,
    icon: Painter?,
    rightView: (@Composable () -> Unit)? = null,
    showDivider: Boolean = true
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.padding(vertical = 10.dp)
            ) {
                IconWithText(
                    text,
                    icon
                )
            }
            if (rightView != null) {
                rightView()
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .align(Alignment.BottomStart),
                color = LocalColors.current.horizontalDivider,
                thickness = 1.0.dp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingPreview() {

    WeatecTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            IconAndTextRow(
                text = "40 Sportsman Lane Velit qui veli",
                icon = painterResource(R.drawable.ic_email),
            )

            IconAndTextRow(
                text = "40 Sportsman Lane Velit qui veli",
                icon = painterResource(R.drawable.ic_email),
                rightView = {
                    ColoredLabel("Admin", ColorType.Green)
                }
            )

            IconAndTextRow(
                text = "40 Sportsman Lane\nVelit qui velit sun\nAL, 54535",
                icon = painterResource(R.drawable.ic_email),
            )
        }
    }
}