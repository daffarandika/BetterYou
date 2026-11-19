package com.itsrobocon.betteryou.feature_home.ui

data class HomeTaskUi(
    val activeTaskId: Long = 0L,
    val taskId: Long = 0L,
    val name: String = "",
    val description: String = "",
    val coinReward: Int = 0,
    val done: Boolean = false,
)
