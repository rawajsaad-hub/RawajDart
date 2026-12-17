package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.local.AppThemeMode

private val LightColorScheme = lightColorScheme(
    primary = RawajPlum,
    onPrimary = Color.White,
    primaryContainer = RawajPlumContainer,
    onPrimaryContainer = RawajOnPlumContainer,
    secondary = RawajCyan,
    onSecondary = Color.White,
    secondaryContainer = RawajCyanContainer,
    onSecondaryContainer = RawajOnCyanContainer,
    tertiary = RawajGold,
    onTertiary = Color.White,
    tertiaryContainer = RawajGoldContainer,
    onTertiaryContainer = RawajOnGoldContainer,
    background = RawajBackgroundLight,
    onBackground = RawajTextPrimaryLight,
    surface = RawajSurfaceLight,
    onSurface = RawajTextPrimaryLight,
    surfaceVariant = RawajSurfaceVariantLight,
    onSurfaceVariant = RawajTextSecondaryLight,
    outline = RawajOutlineLight,
    error = RawajError,
    onError = Color.White,
    errorContainer = RawajErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = RawajPlumLightDark,
    onPrimary = RawajPlumDeep,
    primaryContainer = RawajPlumContainerDark,
    onPrimaryContainer = RawajPlumContainer,
    secondary = RawajCyanDark,
    onSecondary = RawajOnCyanContainer,
    secondaryContainer = RawajCyanContainerDark,
    onSecondaryContainer = RawajCyanContainer,
    tertiary = RawajGoldDark,
    onTertiary = RawajOnGoldContainer,
    tertiaryContainer = RawajGoldContainerDark,
    onTertiaryContainer = RawajGoldContainer,
    background = RawajBackgroundDark,
    onBackground = RawajTextPrimaryDark,
    surface = RawajSurfaceDark,
    onSurface = RawajTextPrimaryDark,
    surfaceVariant = RawajSurfaceVariantDark,
    onSurfaceVariant = RawajTextSecondaryDark,
    outline = RawajOutlineDark,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A)
)

private val AdminLightColorScheme = lightColorScheme(
    primary = AdminPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = RawajPlum,
    onSecondary = Color.White,
    secondaryContainer = RawajPlumContainer,
    onSecondaryContainer = RawajOnPlumContainer,
    tertiary = RawajGold,
    onTertiary = Color.White,
    background = AdminSurface,
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2ECEC),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

val RawajShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RawajDartTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RawajTypography,
            shapes = RawajShapes,
            content = content
        )
    }
}

@Composable
fun RawajAdminTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AdminLightColorScheme,
            typography = RawajTypography,
            shapes = RawajShapes,
            content = content
        )
    }
}
