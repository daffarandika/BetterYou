package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.dao.ActiveTaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.TaskDao
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.db.entity.TaskToActiveTask
import com.itsrobocon.betteryou.feature_home.ui.HomeTaskUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val activeTaskDao: ActiveTaskDao,
    private val dataStoreManager: DataStoreManager,
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    override suspend fun getTaskById(id: Long): Task? = taskDao.getTaskById(id)

    override fun getTasksWithActiveTasks(): Flow<List<TaskToActiveTask>> =
        taskDao.getTasksWithActiveTasks()

    override suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)

    override suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    override suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    override fun getAllActiveTasks(): Flow<List<ActiveTask>> = activeTaskDao.getAllActiveTasks()

    override suspend fun insertActiveTask(activeTask: ActiveTask): Long =
        activeTaskDao.insertActiveTask(activeTask)

    override suspend fun updateActiveTask(activeTask: ActiveTask) =
        activeTaskDao.updateActiveTask(activeTask)

    // shortcut: the balance lives in DataStore, so it is updated after (not inside) the Room transaction;
    // a crash in between leaves balance != SUM(coin_transactions). Upgrade: derive balance from SUM(amount) per PRD 7.2.
    override suspend fun completeActiveTask(activeTask: ActiveTask, taskName: String, coinReward: Int) {
        val changed = activeTaskDao.setDoneAndRecord(
            id = activeTask.id,
            isDone = true,
            transaction = CoinTransaction(
                amount = coinReward,
                title = "Completed: $taskName",
                sourceTaskId = activeTask.taskId,
            ),
        )
        if (changed) dataStoreManager.addCoins(coinReward)
    }

    override suspend fun uncompleteActiveTask(activeTask: ActiveTask, taskName: String, coinReward: Int) {
        val changed = activeTaskDao.setDoneAndRecord(
            id = activeTask.id,
            isDone = false,
            transaction = CoinTransaction(
                amount = -coinReward,
                title = "Unchecked: $taskName",
                sourceTaskId = activeTask.taskId,
            ),
        )
        if (changed) dataStoreManager.subtractCoins(coinReward)
    }

    override suspend fun deleteActiveTask(activeTask: ActiveTask) =
        activeTaskDao.deleteActiveTask(activeTask)

    // shortcut: loads every ActiveTask ever made and filters in memory; move the date filter into SQL when History grows large.
    override fun getActiveTasksAsHomeTaskUi(epochDay: Long): Flow<List<HomeTaskUi>> =
        taskDao.getTasksWithActiveTasks().map { it.toHomeTaskUiList(epochDay) }
}
