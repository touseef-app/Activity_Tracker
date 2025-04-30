package com.example.weatec.ui

import androidx.compose.runtime.Composable
import com.example.weatec.ui.theme.WeatecTheme


@Composable
internal fun ThemedPreview(
    content: @Composable () -> Unit
) {
    WeatecTheme {
        content()
    }
}

