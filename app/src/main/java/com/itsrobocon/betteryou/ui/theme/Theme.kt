package com.itsrobocon.betteryou.ui.theme

import android.app.Activity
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
    primary = WarmAmberDarkCTA,              // #E8AB3E (Glows gently against dark green)
    onPrimary = DarkForestBg,                // #121916 (Deep Dark Text inside Yellow Button)

    background = DarkForestBg,               // #121916
    onBackground = SoftSageText,             // #E2E9E1

    surface = DarkMossCard,                  // #1A2420
    onSurface = SoftSageText,                // #E2E9E1
    surfaceVariant = DarkForestBg,
    onSurfaceVariant = MutedSageText,        // #A3B3A9

    secondary = MutedSageText,
    onSecondary = DarkForestBg,

    outline = MutedSageText.copy(alpha = 0.2f)
)

private val LightColorScheme = lightColorScheme(
    primary = HoneyGoldCTA,                  // #F6BD53
    onPrimary = DeepSlateForest,             // #1F2925 (High Contrast Dark Text)

    background = SoftSageBg,                 // #F7F9F6
    onBackground = DeepSlateForest,          // #1F2925

    surface = MutedSageCard,                 // #E2E9E1
    onSurface = DeepSlateForest,             // #1F2925
    surfaceVariant = SoftSageBg,
    onSurfaceVariant = EarthySlate,          // #526058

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