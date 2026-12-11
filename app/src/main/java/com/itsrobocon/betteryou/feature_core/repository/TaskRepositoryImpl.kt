package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.dao.ActiveTaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.TaskDao
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.db.entity.TaskToActiveTask
import com.itsrobocon.betteryou.feature_home.ui.HomeTaskUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val activeTaskDao: ActiveTaskDao,
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    override suspend fun getTaskById(id: Long): Task? = taskDao.getTaskById(id)

    override fun getTasksWithActiveTasks(): Flow<List<TaskToActiveTask>> =
        taskDao.getTasksWithActiveTasks()

    override suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)

    override suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    override suspend fun deleteTask(task: Task) = taskDao.archiveTask(task.id)

    override fun getAllActiveTasks(): Flow<List<ActiveTask>> = activeTaskDao.getAllActiveTasks()

    override suspend fun insertActiveTask(activeTask: ActiveTask): Long =
        activeTaskDao.insertActiveTask(activeTask)

    override suspend fun updateActiveTask(activeTask: ActiveTask) =
        activeTaskDao.updateActiveTask(activeTask)

    override suspend fun completeActiveTask(activeTask: ActiveTask, taskName: String): Boolean =
        activeTaskDao.setDoneAndRecord(activeTask.id, isDone = true, title = "Completed: $taskName")

    override suspend fun uncompleteActiveTask(activeTask: ActiveTask, taskName: String): Boolean =
        activeTaskDao.setDoneAndRecord(activeTask.id, isDone = false, title = "Unchecked: $taskName")

    override suspend fun deleteActiveTask(activeTask: ActiveTask) =
        activeTaskDao.deleteActiveTask(activeTask)

    // shortcut: loads every ActiveTask ever made and filters in memory; move the date filter into SQL when History grows large.
    override fun getActiveTasksAsHomeTaskUi(epochDay: Long): Flow<List<HomeTaskUi>> =
        taskDao.getTasksWithActiveTasks().map { it.toHomeTaskUiList(epochDay) }
}
