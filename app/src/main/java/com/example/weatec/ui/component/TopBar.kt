package com.example.weatec.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatec.R

@Composable
fun TopBar(
    text: String,
    onBackPress: () -> Unit,
) = Row {
    Icon(
        painterResource(id = R.drawable.ic_back),
        modifier = Modifier
            .size(24.dp)
            .clickable { onBackPress.invoke() },
        contentDescription = "drawable_icons",
        tint = MaterialTheme.colorScheme.tertiary,
    )
    Spacer(Modifier.width(dimensionResource(id = R.dimen.padding_10)))
    Text(
        modifier = Modifier.align(Alignment.CenterVertically),
        text = text,
        color = MaterialTheme.colorScheme.tertiary,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W700)
    )
}

