package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import kotlinx.coroutines.flow.Flow

interface CoinRepository {
    val userCoinBalance: Flow<Int>
    val userName: Flow<String>
    suspend fun saveUserName(name: String)
    fun getAllTransactions(): Flow<List<CoinTransaction>>
    suspend fun addCoins(amount: Int, title: String)
    suspend fun subtractCoins(amount: Int, title: String): Boolean
}
