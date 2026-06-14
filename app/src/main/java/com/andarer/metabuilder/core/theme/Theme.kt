package com.andarer.metabuilder.core.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DevBlue80,
    secondary = DevEmerald80,
    tertiary = DevPink80,
    background = SlatedDarkBackground,
    surface = SlatedDarkBackground,
    onPrimary = SlatedDarkBackground,
    onSecondary = SlatedDarkBackground,
    onBackground = SlatedLightBackground,
    onSurface = SlatedLightBackground
)

private val LightColorScheme = lightColorScheme(
    primary = DevBlue40,
    secondary = DevEmerald40,
    tertiary = DevPink40,
    background = SlatedLightBackground,
    surface = SlatedLightBackground,
    onPrimary = SlatedLightBackground,
    onSecondary = SlatedLightBackground,
    onBackground = SlatedDarkBackground,
    onSurface = SlatedDarkBackground
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set to true by default to leverage Android 12+'s dynamic material extraction!
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
