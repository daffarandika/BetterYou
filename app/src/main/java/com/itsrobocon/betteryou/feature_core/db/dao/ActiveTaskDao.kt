package com.itsrobocon.betteryou.feature_core.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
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

    /** Returns 1 only if the flag actually flipped, so repeated taps cannot pay out twice. */
    @Query("UPDATE active_tasks SET done = :isDone WHERE active_task_id = :id AND done != :isDone")
    suspend fun updateDoneStatus(id: Long, isDone: Boolean): Int

    @Insert
    suspend fun insertCoinTransaction(transaction: CoinTransaction): Long

    /** Flips done and logs the coin transaction atomically; false (and nothing written) if already in that state. */
    @Transaction
    suspend fun setDoneAndRecord(id: Long, isDone: Boolean, transaction: CoinTransaction): Boolean {
        if (updateDoneStatus(id, isDone) != 1) return false
        insertCoinTransaction(transaction)
        return true
    }

    @Delete
    suspend fun deleteActiveTask(activeTask: ActiveTask)

    @Query("DELETE FROM active_tasks WHERE active_task_id = :id")
    suspend fun deleteActiveTaskById(id: Long)
}
