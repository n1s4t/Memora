package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.model.AppSettings
import com.example.model.AppThemeMode

@Composable
fun MemoraTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val darkTheme = when (settings.themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val accent = Color(settings.accentPalette.primaryHex)
    val secondaryAccent = Color(settings.accentPalette.secondaryHex)
    val surface = if (darkTheme) Color(0xFF1C211F) else Color(0xFFFFFDF9)
    val background = if (darkTheme) Color(0xFF151917) else Color(0xFFF8F7F3)
    val ink = if (darkTheme) Color(0xFFF1F3EF) else Color(0xFF222723)
    val mutedInk = if (darkTheme) Color(0xFFB6C1BA) else Color(0xFF505C55)
    val accentForeground = if (darkTheme) Color(0xFF17211C) else Color.White
    val primary = lerp(accent, if (darkTheme) Color.White else Color.Black, if (darkTheme) 0.48f else 0.34f)
    val secondary = lerp(secondaryAccent, if (darkTheme) Color.White else Color.Black, if (darkTheme) 0.48f else 0.40f)
    val surfaceVariant = if (darkTheme) Color(0xFF282F2B) else Color(0xFFECEFE9)
    val border = if (darkTheme) Color(0xFF829087) else Color(0xFF727E76)
    val subtleBorder = if (darkTheme) Color(0xFF444E47) else Color(0xFFD4DCD4)

    val colorScheme = (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = accentForeground,
        primaryContainer = lerp(surface, primary, 0.12f),
        onPrimaryContainer = ink,
        secondary = secondary,
        onSecondary = accentForeground,
        secondaryContainer = lerp(surface, secondary, 0.12f),
        onSecondaryContainer = ink,
        background = background,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = mutedInk,
        surfaceTint = primary,
        outline = border,
        outlineVariant = subtleBorder
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val typography = createAppTypography(settings.fontStyle, settings.textScale.scaleFactor)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}

// Backward compatibility aliases
@Composable
fun NudgeItTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    MemoraTheme(settings = settings, content = content)
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    MemoraTheme(content = content)
}
