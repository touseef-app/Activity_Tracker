package com.example.weatec.core.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.weatec.R

@Composable
fun CustomDialog(
    primaryButtonTitle: String,
    onActionClick: () -> Unit = {},
    onCloseClick: () -> Unit = {},
    content: (@Composable () -> Unit)
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            IconButton(
                onCloseClick,
            ) {
                Icon(
                    painterResource(R.drawable.ic_cross),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Box(
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                content()
            }

            FilledButton(
                primaryButtonTitle,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                onActionClick()
            }
        }
    }
}