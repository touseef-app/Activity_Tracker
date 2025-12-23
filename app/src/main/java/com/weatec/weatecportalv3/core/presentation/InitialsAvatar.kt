package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
) {
    val parts = name.trim().split("\\s+".toRegex())

    val initials = when {
        parts.size >= 2 -> {
            // First letters of first two words
            parts.take(2).joinToString("") { it.first().uppercaseChar().toString() }
        }
        parts.size == 1 && parts[0].length >= 2 -> {
            // First two letters of single word
            parts[0].take(2).uppercase()
        }
        parts.isNotEmpty() -> {
            // Fallback: just first letter
            parts[0].first().uppercaseChar().toString()
        }
        else -> "?" // Empty name fallback
    }

    Box(
        modifier = modifier
            .size(60.dp) // Avatar size
            .clip(CircleShape)
            .background( MaterialTheme.colorScheme.primary),
//            .border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White/*MaterialTheme.colorScheme.primary*/,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}