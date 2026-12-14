package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.db.entity.TaskToActiveTask
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeTaskUiMappingTest {

    private val today = 20_000L

    @Test
    fun everyActiveTaskOfATask_becomesItsOwnCard() {
        val solat = TaskToActiveTask(
            task = Task(id = 1, name = "Solat", coinReward = 5),
            activeTasks = (1L..5L).map { ActiveTask(id = it, taskId = 1, date = today) },
        )
        val neverAdded = TaskToActiveTask(task = Task(id = 2), activeTasks = emptyList())

        val cards = listOf(solat, neverAdded).toHomeTaskUiList(today)

        assertEquals((1L..5L).toList(), cards.map { it.activeTaskId })
    }

    @Test
    fun onlyActiveTasksOfTheGivenDay_becomeCards() {
        val solat = TaskToActiveTask(
            task = Task(id = 1, name = "Solat", coinReward = 5),
            activeTasks = listOf(
                ActiveTask(id = 1, taskId = 1, date = today - 1, done = false),
                ActiveTask(id = 2, taskId = 1, date = today),
                ActiveTask(id = 3, taskId = 1, date = today + 1),
            ),
        )

        val cards = listOf(solat).toHomeTaskUiList(today)

        assertEquals(listOf(2L), cards.map { it.activeTaskId })
    }
}
