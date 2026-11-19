package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.dao.ActiveTaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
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
    private val coinTransactionDao: CoinTransactionDao,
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

    override suspend fun completeActiveTask(activeTask: ActiveTask, taskName: String, coinReward: Int) {
        activeTaskDao.updateActiveTask(activeTask.copy(done = true))
        if (coinReward > 0) {
            dataStoreManager.addCoins(coinReward)
            coinTransactionDao.insertTransaction(
                CoinTransaction(
                    amount = coinReward,
                    title = "Completed: $taskName",
                    sourceTaskId = activeTask.taskId,
                ),
            )
        }
    }

    override suspend fun uncompleteActiveTask(activeTask: ActiveTask, taskName: String, coinReward: Int) {
        activeTaskDao.updateActiveTask(activeTask.copy(done = false))
        if (coinReward > 0) {
            dataStoreManager.subtractCoins(coinReward)
            coinTransactionDao.insertTransaction(
                CoinTransaction(
                    amount = -coinReward,
                    title = "Unchecked: $taskName",
                    sourceTaskId = activeTask.taskId,
                ),
            )
        }
    }

    override suspend fun deleteActiveTask(activeTask: ActiveTask) =
        activeTaskDao.deleteActiveTask(activeTask)

    override fun getAllActiveTasksAsHomeTaskUi(): Flow<List<HomeTaskUi>> =
        taskDao.getTasksWithActiveTasks().map { tasksWithActive ->
            tasksWithActive.mapNotNull { it.toHomeTaskUi() }
        }

    override fun getActiveTasksAsHomeTaskUi(): Flow<List<HomeTaskUi>> =
        getAllActiveTasksAsHomeTaskUi()
}
