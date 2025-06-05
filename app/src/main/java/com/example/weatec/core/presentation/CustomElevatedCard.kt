package com.example.weatec.core.presentation

import android.R.attr.onClick
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.weatec.ui.theme.WeatecTheme

@Composable
fun CustomElevatedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(MaterialTheme.shapes.medium.topEnd),
    colors: CardColors = CardDefaults.elevatedCardColors(),
    elevation: CardElevation = CardDefaults.elevatedCardElevation(),
    addShadow: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val finalModifier = if (onClick != null) {
        Modifier
            .shadow(
                1.5.dp, shape, clip = false
            )
            .clip(shape)
            .clickable { onClick() }
    } else {
        Modifier
            .shadow(
                if (addShadow)  1.5.dp else 0.dp, shape, clip = false
            )
            .clip(shape)
    }
    Box(
        modifier = modifier
    ) {
        ElevatedCard(
            modifier = finalModifier, colors = colors, content = content, elevation = elevation
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CustomElevatedCardPreview() {
    WeatecTheme {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            CustomElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {},
            ) {
                Text("asd", modifier = Modifier.padding(12.dp))
            }

            CustomElevatedCard(
                modifier = Modifier.padding(8.dp),
                onClick = {},
            ) {
                Text("asd", modifier = Modifier.padding(12.dp))
            }
        }
    }
}