package com.itsrobocon.betteryou.feature_home.ui

import com.itsrobocon.betteryou.feature_core.db.entity.Task

data class HomeUiState (
    val activeTasks: List<HomeTaskUi> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val coin: Int = 0,
    val isLoading: Boolean = false,
    val newTaskName: String = "",
    val newTaskDescription: String = "",
    val newTaskCoinReward: String = "",
    val newTaskNameError: String? = null,
    val newTaskDescriptionError: String? = null,
    val newTaskCoinRewardError: String? = null
)