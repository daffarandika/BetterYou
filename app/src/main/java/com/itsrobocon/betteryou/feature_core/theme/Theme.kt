package com.itsrobocon.betteryou.feature_core.theme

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
    primary = WarmAmberDarkCTA,
    onPrimary = DarkForestBg,

    background = DarkForestBg,
    onBackground = SoftSageText,

    surface = DarkMossCard,
    onSurface = SoftSageText,
    surfaceVariant = DarkForestBg,
    onSurfaceVariant = MutedSageText,

    secondary = MutedSageText,
    onSecondary = DarkForestBg,

    outline = MutedSageText.copy(alpha = 0.2f)
)

private val LightColorScheme = lightColorScheme(
    primary = HoneyGoldCTA,
    onPrimary = DeepSlateForest,

    background = SoftSageBg,
    onBackground = DeepSlateForest,

    surface = MutedSageCard,
    onSurface = DeepSlateForest,
    surfaceVariant = SoftSageBg,
    onSurfaceVariant = EarthySlate,

    secondary = EarthySlate,
    onSecondary = SoftSageBg,

    outline = EarthySlate.copy(alpha = 0.3f)
)

@Composable
fun BetterYouTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}