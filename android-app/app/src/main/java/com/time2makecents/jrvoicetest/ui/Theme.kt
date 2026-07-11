package com.time2makecents.jrvoicetest.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JrVoiceColors = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFFF59E0B),
    secondary = androidx.compose.ui.graphics.Color(0xFF94A3B8),
    tertiary = androidx.compose.ui.graphics.Color(0xFF22C55E),
    background = androidx.compose.ui.graphics.Color(0xFF0F172A),
    surface = androidx.compose.ui.graphics.Color(0xFF111827),
)

@Composable
fun JrVoiceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JrVoiceColors,
        content = content,
    )
}
