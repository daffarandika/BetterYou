package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.db.entity.TaskToActiveTask
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: Long): Task?
    fun getTasksWithActiveTasks(): Flow<List<TaskToActiveTask>>
    suspend fun insertTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(task: Task)

    fun getAllActiveTasks(): Flow<List<ActiveTask>>
    suspend fun insertActiveTask(activeTask: ActiveTask): Long
    suspend fun updateActiveTask(activeTask: ActiveTask)
    suspend fun completeActiveTask(activeTask: ActiveTask, taskName: String, coinReward: Int)
    suspend fun uncompleteActiveTask(activeTask: ActiveTask, taskName: String, coinReward: Int)
    suspend fun deleteActiveTask(activeTask: ActiveTask)
}
