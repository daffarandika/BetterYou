package com.itsrobocon.betteryou.feature_core.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.db.entity.TaskToActiveTask
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE task_id = :id")
    suspend fun getTaskById(id: Long): Task?

    @Transaction
    @Query("SELECT * FROM tasks")
    fun getTasksWithActiveTasks(): Flow<List<TaskToActiveTask>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE task_id = :id")
    suspend fun getTaskWithActiveTaskById(id: Long): TaskToActiveTask?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)
}
