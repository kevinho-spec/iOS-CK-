package com.kevinho.iosck.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CameraDarkPalette = darkColorScheme(
    primary = Color(0xFFE8D64F),
    onPrimary = Color(0xFF171717),
    secondary = Color(0xFFBEB9A5),
    background = Color(0xFF050505),
    surface = Color(0xFF191919),
    onSurface = Color(0xFFF4F2ED),
    surfaceVariant = Color(0xFF292929),
)

@Composable
fun IOSCKTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CameraDarkPalette,
        content = content,
    )
}
