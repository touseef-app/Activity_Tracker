package com.example.weatec.core.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.ui.theme.LocalColors

@Composable
fun NextButton(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_horizontal_buttons))
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.clickable(onClick = {
                onClick()
            }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium.merge(
                    color = LocalColors.current.textFieldHint
                ),
            )
            Icon(
                painterResource(R.drawable.ic_back),
                contentDescription = null,
                modifier = Modifier.scale(scaleX = -1.0f, scaleY = 1.0f),
                tint = LocalColors.current.textFieldHint
            )
        }
    }
}
