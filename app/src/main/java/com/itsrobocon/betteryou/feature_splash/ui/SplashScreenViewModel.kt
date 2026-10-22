package com.itsrobocon.betteryou.feature_splash.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SplashScreenViewModel(
    dataStoreManager: DataStoreManager,
) : ViewModel() {
    val uiState: StateFlow<SplashUiState> = dataStoreManager.userName
        .map { username ->
            SplashUiState.Success(hasUsername = username.isNotEmpty())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SplashUiState.Loading
        )
}
