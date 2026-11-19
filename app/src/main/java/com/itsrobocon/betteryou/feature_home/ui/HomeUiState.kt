package com.itsrobocon.betteryou.feature_home.ui

import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask

data class HomeUiState (
    val tasks: List<HomeTaskUi> = emptyList(),
    val coin: Int = 0,
    val isLoading: Boolean = false,
)