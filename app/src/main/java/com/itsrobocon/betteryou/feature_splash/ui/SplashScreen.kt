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
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashScreen(
    uiState: SplashUiState,
    onNavigateToSetup: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val text = when (uiState) {
        is SplashUiState.Success ->
            if (uiState.hasUsername) "Welcome back!" else "Nice to meet you!"
        else -> ""
    }

    LaunchedEffect(uiState) {
        if (uiState is SplashUiState.Success) {
            delay(500L.milliseconds)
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
            text = text,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}