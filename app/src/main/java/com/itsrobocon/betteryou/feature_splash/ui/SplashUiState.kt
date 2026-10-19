package com.itsrobocon.betteryou.feature_splash.ui

sealed interface SplashUiState {
    object Loading : SplashUiState
    data class Success(val hasUsername: Boolean) : SplashUiState
}