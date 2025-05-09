package com.example.weatec.core.presentation

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.weatec.R
import nl.qrfit.qrfit.composeViews.Loader

@Composable
fun ProgressDialog(
    modifier: Modifier = Modifier.wrapContentSize(),
    progressColor: Color = MaterialTheme.colorScheme.tertiary,
    roundedRadius: Dp = dimensionResource(R.dimen.padding_10),
) {
    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        onDismissRequest = { }
    ) {
        Column(
            modifier = Modifier
                .background(
                    shape = RoundedCornerShape(roundedRadius),
                    color = MaterialTheme.colorScheme.surface
                )
                .padding(dimensionResource(R.dimen.padding_20)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = {
                Row(
                    modifier = modifier,
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Loader()
                }
            }
        )
    }
}