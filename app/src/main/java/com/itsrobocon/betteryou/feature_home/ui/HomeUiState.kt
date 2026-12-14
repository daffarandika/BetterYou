package com.itsrobocon.betteryou.feature_home.ui

import com.itsrobocon.betteryou.feature_core.db.entity.Task

data class HomeUiState (
    val activeTasks: List<HomeTaskUi> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val coin: Int = 0,
    val undoableIds: Set<Long> = emptySet()
)
