package com.rebuildingminds.mandalaflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MandalaColorScheme = lightColorScheme(
    primary = BgPrimary,
    onPrimary = Color.White,
    secondary = AccentPurple,
    onSecondary = Color.White,
    tertiary = AccentBlue,
    background = BgPrimary,
    surface = CardBg,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFF5F5F5),
    outline = Color(0xFFE0E0E0)
)

@Composable
fun MandalaFlowTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BgPrimary.toArgb()
            window.navigationBarColor = BgPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = MandalaColorScheme,
        typography = MandalaTypography,
        content = content
    )
}
