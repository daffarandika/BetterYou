package com.itsrobocon.betteryou.feature_core.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CoinTransactionDao {

    @Query("SELECT * FROM coin_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<CoinTransaction>>

    @Query("SELECT * FROM coin_transactions WHERE transaction_id = :id")
    suspend fun getTransactionById(id: Long): CoinTransaction?

    @Query("SELECT SUM(amount) FROM coin_transactions")
    fun getTotalBalance(): Flow<Int?>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM coin_transactions")
    suspend fun balance(): Int

    /** Inserts the (negative) spend only if the balance covers it; check and write share one transaction. */
    @Transaction
    suspend fun spendIfAffordable(tx: CoinTransaction): Boolean {
        if (balance() < -tx.amount) return false
        insertTransaction(tx)
        return true
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CoinTransaction): Long
}
