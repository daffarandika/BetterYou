package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.db.entity.TaskToActiveTask
import com.itsrobocon.betteryou.feature_home.ui.HomeTaskUi
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: Long): Task?
    fun getTasksWithActiveTasks(): Flow<List<TaskToActiveTask>>
    suspend fun insertTask(task: Task): Long
    suspend fun updateTask(task: Task)
    /** Hides the habit; its existing ActiveTasks stay. */
    suspend fun deleteTask(task: Task)

    fun getAllActiveTasks(): Flow<List<ActiveTask>>
    suspend fun insertActiveTask(activeTask: ActiveTask): Long
    suspend fun updateActiveTask(activeTask: ActiveTask)
    /** False if nothing changed (already done). The reward is read from the DB, not passed in. */
    suspend fun completeActiveTask(activeTask: ActiveTask, taskName: String): Boolean
    /** False only if the balance can no longer cover taking the reward back (already not done counts as success). */
    suspend fun uncompleteActiveTask(activeTask: ActiveTask, taskName: String): Boolean
    suspend fun deleteActiveTask(activeTask: ActiveTask)

    /** Cards for the ActiveTasks dated [epochDay] (LocalDate.toEpochDay()). */
    fun getActiveTasksAsHomeTaskUi(epochDay: Long): Flow<List<HomeTaskUi>>
}

fun TaskToActiveTask.toHomeTaskUiList(epochDay: Long): List<HomeTaskUi> =
    activeTasks.filter { it.date == epochDay }.map { active ->
        HomeTaskUi(
            activeTaskId = active.id,
            taskId = task.id,
            name = task.name,
            description = task.description,
            coinReward = task.coinReward,
            done = active.done,
        )
    }

fun List<TaskToActiveTask>.toHomeTaskUiList(epochDay: Long): List<HomeTaskUi> =
    flatMap { it.toHomeTaskUiList(epochDay) }
