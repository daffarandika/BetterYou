package com.itsrobocon.betteryou.feature_core.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import kotlinx.coroutines.flow.Flow

@Dao
interface ToDoDao {

    @Query("SELECT * FROM todos ORDER BY done ASC, todo_id DESC")
    fun getAll(): Flow<List<ToDo>>

    @Insert
    suspend fun insert(todo: ToDo): Long

    @Delete
    suspend fun delete(todo: ToDo)

    /** Returns 1 only if the flag actually flipped, so repeated taps cannot pay out twice. */
    @Query("UPDATE todos SET done = :isDone WHERE todo_id = :id AND done != :isDone")
    suspend fun updateDoneStatus(id: Long, isDone: Boolean): Int

    @Query("SELECT * FROM todos WHERE todo_id = :id")
    suspend fun getById(id: Long): ToDo?

    @Query("SELECT COALESCE(SUM(amount), 0) FROM coin_transactions")
    suspend fun getBalance(): Int

    @Insert
    suspend fun insertCoinTransaction(transaction: CoinTransaction): Long

    /**
     * Flips done and logs the reward read from the DB row, atomically (no transaction when the reward is 0).
     * Completing: false if already done. Undoing: true if already not done (nothing to undo),
     * false only when the reward was already spent; nothing is written whenever false.
     */
    @Transaction
    suspend fun setDoneAndRecord(id: Long, isDone: Boolean): Boolean {
        val todo = getById(id) ?: return !isDone
        if (todo.done == isDone) return !isDone
        val reward = todo.coinReward
        if (!isDone && getBalance() < reward) return false
        if (updateDoneStatus(id, isDone) != 1) return false
        if (reward > 0) insertCoinTransaction(
            if (isDone) CoinTransaction(amount = reward, title = "Completed: ${todo.title}")
            else CoinTransaction(amount = -reward, title = "Unchecked: ${todo.title}")
        )
        return true
    }
}
