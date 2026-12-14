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

    @Query("SELECT COALESCE(SUM(amount), 0) FROM coin_transactions")
    suspend fun coinBalance(): Int

    /** The current coinReward of the habit this ActiveTask came from. */
    @Query(
        "SELECT t.coinReward FROM active_tasks a JOIN tasks t ON t.task_id = a.task_source_id " +
            "WHERE a.active_task_id = :id"
    )
    suspend fun getCoinReward(id: Long): Int?

    /**
     * Flips done and logs the habit's current reward (read from the DB) under [title], atomically.
     * Completing: false if already done. Undoing: true if already not done (nothing to undo),
     * false only when the reward was already spent; nothing is written whenever false.
     */
    @Transaction
    suspend fun setDoneAndRecord(id: Long, isDone: Boolean, title: String): Boolean {
        val active = getActiveTaskById(id) ?: return !isDone
        if (active.done == isDone) return !isDone
        val reward = getCoinReward(id) ?: return false
        if (!isDone && coinBalance() < reward) return false
        if (updateDoneStatus(id, isDone) != 1) return false
        insertCoinTransaction(
            CoinTransaction(amount = if (isDone) reward else -reward, title = title, sourceTaskId = active.taskId)
        )
        return true
    }

    @Delete
    suspend fun deleteActiveTask(activeTask: ActiveTask)

    @Query("DELETE FROM active_tasks WHERE active_task_id = :id")
    suspend fun deleteActiveTaskById(id: Long)
}
