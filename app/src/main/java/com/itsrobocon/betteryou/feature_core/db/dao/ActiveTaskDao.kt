package com.itsrobocon.betteryou.feature_core.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import kotlinx.coroutines.flow.Flow

@Dao
interface ActiveTaskDao {

    @Query("SELECT * FROM active_tasks")
    fun getAllActiveTasks(): Flow<List<ActiveTask>>

    @Query("SELECT * FROM active_tasks WHERE active_task_id = :id")
    suspend fun getActiveTaskById(id: Long): ActiveTask?

    @Query("SELECT * FROM active_tasks WHERE task_source_id = :taskId")
    fun getActiveTasksByTaskId(taskId: Long): Flow<List<ActiveTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActiveTask(activeTask: ActiveTask): Long

    @Update
    suspend fun updateActiveTask(activeTask: ActiveTask)

    @Query("UPDATE active_tasks SET done = :isDone WHERE active_task_id = :id")
    suspend fun updateDoneStatus(id: Long, isDone: Boolean)

    @Delete
    suspend fun deleteActiveTask(activeTask: ActiveTask)

    @Query("DELETE FROM active_tasks WHERE active_task_id = :id")
    suspend fun deleteActiveTaskById(id: Long)
}
