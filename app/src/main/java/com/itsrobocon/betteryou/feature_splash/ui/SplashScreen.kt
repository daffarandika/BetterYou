package com.itsrobocon.betteryou.feature_splash.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun SplashScreen(
    uiState: SplashUiState,
    onNavigateToSetup: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(uiState) {
        if (uiState is SplashUiState.Success) {
            if (uiState.hasUsername) {
                onNavigateToHome()
            } else {
                onNavigateToSetup()
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxSize(),
    ) {
        Text(
            text = "SPLASH SCREEN HERE",
            style = MaterialTheme.typography.titleLarge,
        )
    }
}
