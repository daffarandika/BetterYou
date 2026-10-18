package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import kotlinx.coroutines.flow.Flow

class CoinRepositoryImpl(
    private val coinTransactionDao: CoinTransactionDao,
    private val dataStoreManager: DataStoreManager,
) : CoinRepository {

    override val userCoinBalance: Flow<Int> = dataStoreManager.userCoin

    override val userName: Flow<String> = dataStoreManager.userName

    override suspend fun saveUserName(name: String) = dataStoreManager.saveUserName(name)

    override fun getAllTransactions(): Flow<List<CoinTransaction>> =
        coinTransactionDao.getAllTransactions()

    override suspend fun addCoins(amount: Int, title: String) {
        if (amount <= 0) return
        dataStoreManager.addCoins(amount)
        coinTransactionDao.insertTransaction(
            CoinTransaction(
                amount = amount,
                title = title,
            ),
        )
    }

    override suspend fun subtractCoins(amount: Int, title: String): Boolean {
        if (amount <= 0) return false
        val success = dataStoreManager.subtractCoins(amount)
        if (success) {
            coinTransactionDao.insertTransaction(
                CoinTransaction(
                    amount = -amount,
                    title = title,
                ),
            )
        }
        return success
    }
}
