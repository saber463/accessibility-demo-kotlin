package com.weiguangchangxing.tonghang.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF001E2F),
    primaryContainer = Color(0xFF0F3A56),
    onPrimaryContainer = Color(0xFFD6F0FF),
    secondary = Color(0xFFB7C9D6),
    onSecondary = Color(0xFF1F313C),
    background = Color(0xFF07131D),
    onBackground = Color(0xFFEAF4FF),
    surface = Color(0xFF0C1823),
    onSurface = Color(0xFFEAF4FF),
    surfaceVariant = Color(0xFF142838),
    onSurfaceVariant = Color(0xFFD7E3EF),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF5D1A16),
    onErrorContainer = Color(0xFFFFDAD5)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0E5A8A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EEFF),
    onPrimaryContainer = Color(0xFF001D31),
    secondary = Color(0xFF4D6475),
    onSecondary = Color.White,
    background = Color(0xFFF5FAFF),
    onBackground = Color(0xFF15202B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF15202B),
    surfaceVariant = Color(0xFFE8F1F8),
    onSurfaceVariant = Color(0xFF334452),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun 微光同行Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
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
        typography = AppTypography,
        content = content
    )
}

@Composable
fun TongHangTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    微光同行Theme(
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        content = content
    )
}
