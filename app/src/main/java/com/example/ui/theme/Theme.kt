package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.model.AccentPalette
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

    val primaryColor = Color(settings.accentPalette.primaryHex)
    val secondaryColor = Color(settings.accentPalette.secondaryHex)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.25f),
            onPrimaryContainer = Color.White,
            secondary = secondaryColor,
            onSecondary = Color.White,
            secondaryContainer = secondaryColor.copy(alpha = 0.25f),
            onSecondaryContainer = Color.White,
            tertiary = Color(0xFF38BDF8),
            background = Slate950,
            onBackground = Color.White,
            surface = Slate900,
            onSurface = Color.White,
            surfaceVariant = Slate850,
            onSurfaceVariant = Slate400,
            outline = Slate700,
            outlineVariant = Slate800,
            error = Color(0xFFEF4444)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.12f),
            onPrimaryContainer = primaryColor,
            secondary = secondaryColor,
            onSecondary = Color.White,
            secondaryContainer = secondaryColor.copy(alpha = 0.12f),
            onSecondaryContainer = secondaryColor,
            tertiary = Color(0xFF0284C7),
            background = Slate50,
            onBackground = Slate900,
            surface = Color.White,
            onSurface = Slate900,
            surfaceVariant = Slate100,
            onSurfaceVariant = Slate600,
            outline = Slate200,
            outlineVariant = Slate100,
            error = Color(0xFFDC2626)
        )
    }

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
