package com.itsrobocon.betteryou.feature_core.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CoinTransaction): Long

    @Delete
    suspend fun deleteTransaction(transaction: CoinTransaction)

    @Query("DELETE FROM coin_transactions WHERE transaction_id = :id")
    suspend fun deleteTransactionById(id: Long)
}
