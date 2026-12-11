package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CoinRepositoryImpl(
    private val coinTransactionDao: CoinTransactionDao,
    private val dataStoreManager: DataStoreManager,
) : CoinRepository {

    override val coinBalance: Flow<Int> = coinTransactionDao.getTotalBalance().map { it ?: 0 }

    override val userName: Flow<String> = dataStoreManager.userName

    override suspend fun saveUserName(name: String) = dataStoreManager.saveUserName(name)
}
