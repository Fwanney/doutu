package com.example.bean.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// 英伦风清新主题配色方案
private val EnglishLightColorScheme = lightColorScheme(
    primary = OxfordBlue,
    onPrimary = TextOnPrimary,
    primaryContainer = OxfordBlueLight,
    onPrimaryContainer = OxfordBlueDark,

    secondary = SageGreen,
    onSecondary = TextOnPrimary,
    secondaryContainer = SageGreenLight,
    onSecondaryContainer = SageGreenDark,

    tertiary = RosePink,
    onTertiary = TextOnPrimary,
    tertiaryContainer = RosePinkLight,
    onTertiaryContainer = RosePink,

    background = BackgroundIvory,
    onBackground = TextCharcoal,

    surface = SurfaceWhite,
    onSurface = TextCharcoal,
    surfaceVariant = BackgroundMist,
    onSurfaceVariant = TextSlate,

    error = ErrorCoral,
    onError = TextOnPrimary,
)

// 暗色主题
private val EnglishDarkColorScheme = darkColorScheme(
    primary = OxfordBlueLight,
    onPrimary = OxfordBlueDark,
    secondary = SageGreenLight,
    onSecondary = SageGreenDark,
    tertiary = RosePinkLight,
    onTertiary = RosePink,
)

@Composable
fun BeanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EnglishDarkColorScheme else EnglishLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
